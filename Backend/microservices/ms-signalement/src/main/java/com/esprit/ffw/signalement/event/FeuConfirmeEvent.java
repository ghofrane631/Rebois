package com.esprit.ffw.signalement.event;

import java.time.Instant;
import java.util.UUID;

/** Publié avec la clé feu.confirme. signalementId = identifiant Mongo (texte), partagé par tous les services. */
public record FeuConfirmeEvent(UUID eventId, String signalementId, Long secteurId, String gouvernorat,
                               double latitude, double longitude, int intensite, Instant occurredAt) {}
