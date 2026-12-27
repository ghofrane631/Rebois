package com.reboistn.foretservice.dto.response;

import com.reboistn.foretservice.client.SignalementClient.FeuDto;

import java.util.List;

/** Réponse de GET /api/secteurs/{id}/feux : le secteur (Forêt) et ses feux en cours (Signalement). */
public record FeuxSecteurResponse(Long secteurId, String nom, int nombreFeux, List<FeuDto> feux) {
}
