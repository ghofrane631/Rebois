package tn.reboistn.coordination.event;

import java.time.LocalDateTime;

/** Publié à la clôture d'un incident (consommé par Forêt, Signalement, Risque, Ressources et Restauration). */
public record InterventionTerminee(
        String eventId,
        Long incidentId,
        String signalementId,
        Long secteurId,
        String gouvernorat,
        Double surfaceBruleeHa,
        LocalDateTime date) {
}
