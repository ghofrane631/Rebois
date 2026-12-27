package com.reboistn.foretservice.service;

import com.reboistn.foretservice.client.SignalementClient;
import com.reboistn.foretservice.client.SignalementClient.FeuDto;
import com.reboistn.foretservice.dto.response.FeuxSecteurResponse;
import com.reboistn.foretservice.dto.response.SecteurResponse;
import com.reboistn.foretservice.exception.ServiceIndisponibleException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/** Feux en cours dans un secteur : Forêt connaît le secteur, Signalement connaît les feux. */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeuxSecteurService {

    private final SecteurService secteurService;
    private final SignalementClient signalementClient;

    public FeuxSecteurResponse feuxEnCours(Long secteurId) {
        SecteurResponse secteur = secteurService.trouver(secteurId);   // 404 si le secteur n'existe pas
        List<FeuDto> feux = lireFeuxActifs().stream()
                .filter(f -> secteurId.equals(f.secteurId()))
                .toList();
        return new FeuxSecteurResponse(secteur.id(), secteur.nom(), feux.size(), feux);
    }

    /** Appel synchrone (OpenFeign) : on attend la réponse ; si Signalement est en panne, 503. */
    private List<FeuDto> lireFeuxActifs() {
        try {
            return signalementClient.feuxActifs();
        } catch (FeignException e) {
            log.warn("Service Signalement indisponible : {}", e.getMessage());
            throw new ServiceIndisponibleException("Service Signalement indisponible, réessayer plus tard");
        }
    }
}
