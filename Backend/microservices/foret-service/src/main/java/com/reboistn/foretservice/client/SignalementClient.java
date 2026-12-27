package com.reboistn.foretservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Appel SYNCHRONE vers le service Signalement (trouvé par son nom dans Eureka) :
 * lire les feux confirmés en cours. Cette liste est publique, aucun jeton n'est nécessaire.
 */
@FeignClient(name = "signalement")
public interface SignalementClient {

    @GetMapping("/api/signalements/actifs")
    List<FeuDto> feuxActifs();

    /** Partie de la réponse de Signalement utile ici. */
    record FeuDto(String id, Long secteurId, String type, Integer intensite, String statut, String description) {
    }
}
