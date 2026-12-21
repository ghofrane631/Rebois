package tn.esprit.ffw.risque.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Événement CONSOMMÉ par ms-risque (publié par Forêt, clé secteur.cree). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SecteurCree(String eventId, Long secteurId, String code, String vegetation,
                          String gouvernorat, Double latitude, Double longitude) { }
