package tn.esprit.ffw.risque.events;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;

/** Événement CONSOMMÉ par ms-risque (publié par Signalement, clé feu.confirme). eventId (UUID) sert à l'idempotence. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FeuConfirme(String eventId, @JsonAlias("feuId") String signalementId, Long secteurId, Instant occurredAt) { }
