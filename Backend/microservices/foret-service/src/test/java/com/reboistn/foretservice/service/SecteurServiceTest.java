package com.reboistn.foretservice.service;

import com.reboistn.foretservice.dto.request.SecteurRequest;
import com.reboistn.foretservice.dto.response.SecteurResponse;
import com.reboistn.foretservice.entity.*;
import com.reboistn.foretservice.exception.DuplicateResourceException;
import com.reboistn.foretservice.exception.ResourceNotFoundException;
import com.reboistn.foretservice.messaging.Evenements;
import com.reboistn.foretservice.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecteurServiceTest {

    @Mock SecteurRepository secteurRepository;
    @Mock PointRessourceRepository pointRepository;
    @Mock ZoneForestiereRepository foretRepository;
    @Mock EvenementTraiteRepository evenementRepository;
    @Mock ApplicationEventPublisher publisher;

    SecteurService service;
    ZoneForestiere foret;

    @BeforeEach
    void init() {
        service = new SecteurService(secteurRepository, pointRepository, foretRepository, evenementRepository, publisher);
        Region region = Region.builder().id(1L).nom("Nord").gouvernorat("Zaghouan").build();
        Delegation delegation = Delegation.builder().id(1L).nom("Zaghouan").region(region).build();
        foret = ZoneForestiere.builder().id(7L).nom("Foret de Zaghouan").delegation(delegation).build();
    }

    private Secteur secteur(long id, String code, double lat, double lng, double rayon) {
        return Secteur.builder().id(id).code(code).nom(code).latitude(lat).longitude(lng).rayonM(rayon)
                .vegetation("Pin d'Alep").etat(EtatSecteur.INTACT).foret(foret).build();
    }

    @Test
    void creerPubliePuisRenvoieLeGouvernorat() {
        when(foretRepository.findById(7L)).thenReturn(Optional.of(foret));
        when(secteurRepository.existsByCode("ZAG-03")).thenReturn(false);
        when(secteurRepository.save(any())).thenAnswer(i -> {
            Secteur s = i.getArgument(0);
            s.setId(14L);
            return s;
        });

        SecteurResponse r = service.creer(new SecteurRequest("ZAG-03", "Secteur 3", 36.4, 10.1, 2000.0, "Pin d'Alep", 7L));

        assertThat(r.id()).isEqualTo(14L);
        assertThat(r.gouvernorat()).isEqualTo("Zaghouan");
        ArgumentCaptor<Evenements.SecteurCree> evt = ArgumentCaptor.forClass(Evenements.SecteurCree.class);
        verify(publisher).publishEvent(evt.capture());
        assertThat(evt.getValue().secteurId()).isEqualTo(14L);
        assertThat(evt.getValue().gouvernorat()).isEqualTo("Zaghouan");
    }

    @Test
    void creerRefuseUnCodeDejaUtilise() {
        when(foretRepository.findById(7L)).thenReturn(Optional.of(foret));
        when(secteurRepository.existsByCode("ZAG-03")).thenReturn(true);

        assertThatThrownBy(() -> service.creer(new SecteurRequest("ZAG-03", "x", 36.4, 10.1, 2000.0, null, 7L)))
                .isInstanceOf(DuplicateResourceException.class);
        verify(publisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void creerRefuseUneForetInconnue() {
        when(foretRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.creer(new SecteurRequest("X", "x", 36.4, 10.1, 2000.0, null, 99L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void localiserChoisitLeSecteurLePlusProcheDansSonRayon() {
        Secteur loin = secteur(1, "LOIN", 36.50, 10.10, 50_000);
        Secteur proche = secteur(2, "PROCHE", 36.401, 10.101, 5_000);
        Secteur horsRayon = secteur(3, "HORS", 36.9, 10.9, 1_000);
        when(secteurRepository.findAll()).thenReturn(List.of(loin, proche, horsRayon));

        assertThat(service.localiser(36.40, 10.10).code()).isEqualTo("PROCHE");
    }

    @Test
    void localiserRenvoie404HorsDeTousLesRayons() {
        when(secteurRepository.findAll()).thenReturn(List.of(secteur(1, "A", 36.9, 10.9, 1_000)));

        assertThatThrownBy(() -> service.localiser(30.0, 5.0)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void interventionTermineeMarqueLeSecteurBruleUneSeuleFois() {
        Secteur s = secteur(14, "ZAG-03", 36.4, 10.1, 2000);
        when(secteurRepository.findById(14L)).thenReturn(Optional.of(s));
        when(evenementRepository.existsByEventIdAndType("e1", "InterventionTerminee")).thenReturn(false, true);

        Evenements.InterventionTerminee e = new Evenements.InterventionTerminee("e1", 5L, 14L);
        service.surInterventionTerminee(e);
        service.surInterventionTerminee(e);   // doublon

        assertThat(s.getEtat()).isEqualTo(EtatSecteur.BRULE);
        verify(evenementRepository, times(1)).save(any(EvenementTraite.class));
    }

    @Test
    void zoneRestaureeRemetLeSecteurIntact() {
        Secteur s = secteur(14, "ZAG-03", 36.4, 10.1, 2000);
        s.setEtat(EtatSecteur.BRULE);
        when(secteurRepository.findById(14L)).thenReturn(Optional.of(s));

        service.surZoneRestauree(new Evenements.ZoneRestauree("e2", 3L, 14L));

        assertThat(s.getEtat()).isEqualTo(EtatSecteur.INTACT);
    }

    @Test
    void distanceHaversineEstCoherente() {
        // 1 degré de latitude = environ 111 km
        assertThat(SecteurService.distanceM(36.0, 10.0, 37.0, 10.0)).isBetween(110_000.0, 112_500.0);
        assertThat(SecteurService.distanceM(36.0, 10.0, 36.0, 10.0)).isZero();
    }
}
