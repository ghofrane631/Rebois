package com.reboistn.foretservice.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Événements échangés par Forêt sur l'exchange commun ffw.events (JSON). */
public final class Evenements {

    private Evenements() {
    }

    public static final String RK_SECTEUR_CREE = "secteur.cree";
    public static final String RK_INTERVENTION_TERMINEE = "intervention.terminee";
    public static final String RK_ZONE_RESTAUREE = "zone.restauree";

    /** Publié à la création d'un secteur (consommé par Risque). */
    public record SecteurCree(String eventId, Long secteurId, String code, String vegetation,
                              String gouvernorat, Double latitude, Double longitude) {
    }

    /** Consommé : publié par Coordination de crise à la clôture d'un incident. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record InterventionTerminee(String eventId, Long incidentId, Long secteurId) {
    }

    /** Consommé : publié par Restauration quand la couverture végétale atteint le seuil. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ZoneRestauree(String eventId, Long zoneId, Long secteurId) {
    }
}
