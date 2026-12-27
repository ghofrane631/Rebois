package com.reboistn.foretservice.service;

import com.reboistn.foretservice.client.SignalementClient;
import com.reboistn.foretservice.client.SignalementClient.FeuDto;
import com.reboistn.foretservice.dto.response.FeuxSecteurResponse;
import com.reboistn.foretservice.dto.response.SecteurResponse;
import com.reboistn.foretservice.entity.EtatSecteur;
import com.reboistn.foretservice.exception.ServiceIndisponibleException;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

/** Appel synchrone Forêt -> Signalement (client Feign simulé). */
@ExtendWith(MockitoExtension.class)
class FeuxSecteurServiceTest {

    @Mock SecteurService secteurService;
    @Mock SignalementClient signalementClient;
    @InjectMocks FeuxSecteurService service;

    @BeforeEach
    void secteur() {
        when(secteurService.trouver(1L)).thenReturn(new SecteurResponse(1L, "ZAG-03", "Secteur 3", 36.4, 10.1,
                2000.0, "Pin d'Alep", EtatSecteur.INTACT, 7L, "Zaghouan"));
    }

    @Test
    void gardeSeulementLesFeuxDuSecteur() {
        when(signalementClient.feuxActifs()).thenReturn(List.of(
                new FeuDto("a", 1L, "FEU", 4, "CONFIRME", "dans le secteur"),
                new FeuDto("b", 2L, "FEU", 3, "CONFIRME", "autre secteur"),
                new FeuDto("c", null, "FUMEE", 2, "CONFIRME", "secteur inconnu")));

        FeuxSecteurResponse r = service.feuxEnCours(1L);

        assertThat(r.nombreFeux()).isEqualTo(1);
        assertThat(r.feux()).extracting(FeuDto::id).containsExactly("a");
    }

    @Test
    void signalementEnPanne503() {
        Request requete = Request.create(Request.HttpMethod.GET, "/api/signalements/actifs", Map.of(), null,
                StandardCharsets.UTF_8, null);
        when(signalementClient.feuxActifs())
                .thenThrow(new FeignException.ServiceUnavailable("503", requete, null, Map.of()));

        assertThatThrownBy(() -> service.feuxEnCours(1L)).isInstanceOf(ServiceIndisponibleException.class);
    }
}
