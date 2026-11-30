package tn.esprit.forestfirewatch.ressources.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.forestfirewatch.ressources.dto.Dtos.ReservationRequest;
import tn.esprit.forestfirewatch.ressources.dto.Dtos.ReservationResponse;
import tn.esprit.forestfirewatch.ressources.dto.Dtos.ReservationResultat;
import tn.esprit.forestfirewatch.ressources.entity.*;
import tn.esprit.forestfirewatch.ressources.exception.ApiException;
import tn.esprit.forestfirewatch.ressources.repository.ReservationRepository;
import tn.esprit.forestfirewatch.ressources.repository.RessourceRepository;

import java.util.*;

/**
 * Cœur métier du service : réserver les moyens les plus proches d'un feu.
 *
 * Règles :
 *  1. Les moyens sont choisis du plus proche au plus éloigné du feu.
 *  2. Réserve minimale : une caserne garde toujours au moins N camions-citernes disponibles.
 *  3. Tout ou rien : si on ne trouve pas assez de moyens, rien n'est réservé et l'appelant reçoit 409.
 */
@Service
public class ReservationService {

    private final RessourceRepository ressourceRepository;
    private final ReservationRepository reservationRepository;
    private final int reserveMinimale;

    public ReservationService(RessourceRepository ressourceRepository,
                              ReservationRepository reservationRepository,
                              @Value("${ressources.reserve-minimale-camions:1}") int reserveMinimale) {
        this.ressourceRepository = ressourceRepository;
        this.reservationRepository = reservationRepository;
        this.reserveMinimale = reserveMinimale;
    }

    @Transactional
    public ReservationResultat reserver(ReservationRequest req) {
        List<Ressource> libres = new ArrayList<>(
                ressourceRepository.findByTypeAndStatut(req.type(), StatutRessource.DISPONIBLE));

        // Règle 1 : du plus proche au plus éloigné du feu.
        libres.sort(Comparator.comparingDouble(
                r -> Distance.km(req.lat(), req.lng(), r.getLatitude(), r.getLongitude())));

        // Règle 2 : nombre de moyens libres par caserne, pour respecter la réserve minimale.
        Map<Long, Integer> libresParCaserne = new HashMap<>();
        libres.forEach(r -> libresParCaserne.merge(r.getUniteId(), 1, Integer::sum));

        List<Ressource> choisis = new ArrayList<>();
        for (Ressource r : libres) {
            if (choisis.size() == req.nombre()) {
                break;
            }
            int restants = libresParCaserne.get(r.getUniteId());
            if (req.type() == TypeRessource.CAMION_CITERNE && restants - 1 < reserveMinimale) {
                continue; // la caserne doit garder un camion pour un autre feu
            }
            choisis.add(r);
            libresParCaserne.put(r.getUniteId(), restants - 1);
        }

        // Règle 3 : tout ou rien.
        if (choisis.size() < req.nombre()) {
            throw ApiException.conflict("AUCUN_MOYEN_DISPONIBLE",
                    "Demandés : " + req.nombre() + " " + req.type() + ", disponibles : " + choisis.size());
        }

        List<ReservationResponse> reservations = new ArrayList<>();
        for (Ressource r : choisis) {
            r.setStatut(StatutRessource.RESERVEE);
            reservations.add(ReservationResponse.of(reservationRepository.save(new Reservation(r, req.incidentId()))));
        }
        List<Long> ids = choisis.stream().map(Ressource::getId).toList();
        return new ReservationResultat(req.incidentId(), ids, reservations);
    }

    @Transactional(readOnly = true)
    public List<Reservation> parIncident(Long incidentId) {
        return reservationRepository.findByIncidentId(incidentId);
    }

    /** DELETE /api/ressources/reservations/{id} : libère la réservation. Idempotent. */
    @Transactional
    public void liberer(Long reservationId) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> ApiException.notFound("RESERVATION_INCONNUE",
                        "Aucune réservation avec l'id " + reservationId));
        if (r.getStatut() == StatutReservation.ACTIVE) {
            r.liberer();
        }
    }
}
