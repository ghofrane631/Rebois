package com.reboistn.foretservice.service;

import com.reboistn.foretservice.dto.request.PointRequest;
import com.reboistn.foretservice.dto.request.SecteurRequest;
import com.reboistn.foretservice.dto.response.PointResponse;
import com.reboistn.foretservice.dto.response.SecteurResponse;
import com.reboistn.foretservice.dto.response.VegetationResponse;
import com.reboistn.foretservice.entity.*;
import com.reboistn.foretservice.exception.DuplicateResourceException;
import com.reboistn.foretservice.exception.ResourceNotFoundException;
import com.reboistn.foretservice.messaging.Evenements;
import com.reboistn.foretservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Secteurs d'une forêt : création, localisation GPS, état (INTACT / BRULE) et points de ressource. */
@Slf4j
@Service
@RequiredArgsConstructor
public class SecteurService {

    private static final double RAYON_TERRE_M = 6_371_000;

    private final SecteurRepository secteurRepository;
    private final PointRessourceRepository pointRepository;
    private final ZoneForestiereRepository foretRepository;
    private final EvenementTraiteRepository evenementRepository;
    private final ApplicationEventPublisher publisher;

    @Transactional
    public SecteurResponse creer(SecteurRequest request) {
        ZoneForestiere foret = foretRepository.findById(request.foretId())
                .orElseThrow(() -> new ResourceNotFoundException("Forêt", request.foretId()));
        if (secteurRepository.existsByCode(request.code())) {
            throw new DuplicateResourceException("Un secteur avec le code '" + request.code() + "' existe déjà");
        }
        Secteur secteur = secteurRepository.save(Secteur.builder()
                .code(request.code())
                .nom(request.nom())
                .latitude(request.latitude())
                .longitude(request.longitude())
                .rayonM(request.rayonM())
                .vegetation(request.vegetation())
                .etat(EtatSecteur.INTACT)
                .foret(foret)
                .build());
        SecteurResponse reponse = versReponse(secteur);
        publisher.publishEvent(new Evenements.SecteurCree(UUID.randomUUID().toString(), secteur.getId(),
                secteur.getCode(), secteur.getVegetation(), reponse.gouvernorat(),
                secteur.getLatitude(), secteur.getLongitude()));
        return reponse;
    }

    @Transactional(readOnly = true)
    public SecteurResponse trouver(Long id) {
        return versReponse(chercher(id));
    }

    @Transactional(readOnly = true)
    public List<SecteurResponse> lister(EtatSecteur etat) {
        List<Secteur> secteurs = etat == null ? secteurRepository.findAll() : secteurRepository.findByEtat(etat);
        return secteurs.stream().map(this::versReponse).toList();
    }

    /** Secteur dont le rayon contient la position GPS ; en cas de chevauchement, le plus proche. */
    @Transactional(readOnly = true)
    public SecteurResponse localiser(double lat, double lng) {
        return secteurRepository.findAll().stream()
                .filter(s -> distanceM(lat, lng, s.getLatitude(), s.getLongitude()) <= s.getRayonM())
                .min(Comparator.comparingDouble(s -> distanceM(lat, lng, s.getLatitude(), s.getLongitude())))
                .map(this::versReponse)
                .orElseThrow(() -> new ResourceNotFoundException("Aucun secteur à la position " + lat + ", " + lng));
    }

    @Transactional(readOnly = true)
    public VegetationResponse vegetation(Long id) {
        return new VegetationResponse(chercher(id).getVegetation());
    }

    @Transactional(readOnly = true)
    public List<PointResponse> points(Long secteurId) {
        chercher(secteurId);
        return pointRepository.findBySecteurId(secteurId).stream()
                .map(p -> new PointResponse(p.getId(), p.getType(), p.getNom(), p.getLatitude(), p.getLongitude()))
                .toList();
    }

    @Transactional
    public PointResponse ajouterPoint(Long secteurId, PointRequest request) {
        Secteur secteur = chercher(secteurId);
        PointRessource p = pointRepository.save(PointRessource.builder()
                .type(request.type()).nom(request.nom())
                .latitude(request.latitude()).longitude(request.longitude())
                .secteur(secteur).build());
        return new PointResponse(p.getId(), p.getType(), p.getNom(), p.getLatitude(), p.getLongitude());
    }

    // ---------- événements consommés (idempotents)

    @Transactional
    public void surInterventionTerminee(Evenements.InterventionTerminee e) {
        changerEtat(e.eventId(), "InterventionTerminee", e.secteurId(), EtatSecteur.BRULE);
    }

    @Transactional
    public void surZoneRestauree(Evenements.ZoneRestauree e) {
        changerEtat(e.eventId(), "ZoneRestauree", e.secteurId(), EtatSecteur.INTACT);
    }

    private void changerEtat(String eventId, String type, Long secteurId, EtatSecteur etat) {
        if (eventId != null && evenementRepository.existsByEventIdAndType(eventId, type)) {
            log.info("{} {} déjà traité, ignoré", type, eventId);
            return;
        }
        if (secteurId == null) {
            log.warn("{} {} sans secteurId, ignoré", type, eventId);
            return;
        }
        secteurRepository.findById(secteurId).ifPresentOrElse(s -> {
            s.setEtat(etat);
            secteurRepository.save(s);
            log.info("Secteur {} -> {}", secteurId, etat);
        }, () -> log.warn("{} : secteur {} inconnu", type, secteurId));
        if (eventId != null) {
            evenementRepository.save(new EvenementTraite(eventId, type));
        }
    }

    // ---------- utilitaires

    private Secteur chercher(Long id) {
        return secteurRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Secteur", id));
    }

    private SecteurResponse versReponse(Secteur s) {
        String gouvernorat = s.getForet().getDelegation().getRegion().getGouvernorat();
        return new SecteurResponse(s.getId(), s.getCode(), s.getNom(), s.getLatitude(), s.getLongitude(),
                s.getRayonM(), s.getVegetation(), s.getEtat(), s.getForet().getId(), gouvernorat);
    }

    /** Distance en mètres entre deux points GPS (formule de Haversine). */
    static double distanceM(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return 2 * RAYON_TERRE_M * Math.asin(Math.sqrt(a));
    }
}
