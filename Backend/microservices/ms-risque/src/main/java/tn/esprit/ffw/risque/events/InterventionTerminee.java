package tn.esprit.ffw.risque.events;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Événement CONSOMMÉ par ms-risque (publié par Coordination, clé intervention.terminee). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record InterventionTerminee(String eventId, @JsonAlias("feuId") String signalementId, Long secteurId) { }
