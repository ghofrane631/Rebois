package tn.esprit.forestfirewatch.ressources.service;

import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.forestfirewatch.ressources.client.UserClient;
import tn.esprit.forestfirewatch.ressources.dto.Dtos.RessourceRequest;
import tn.esprit.forestfirewatch.ressources.entity.Ressource;
import tn.esprit.forestfirewatch.ressources.entity.StatutRessource;
import tn.esprit.forestfirewatch.ressources.exception.ApiException;
import tn.esprit.forestfirewatch.ressources.repository.RessourceRepository;

import java.util.List;

/** Recensement des moyens et changement de leur statut (maintenance, retour). */
@Service
public class RessourceService {

    private static final Logger log = LoggerFactory.getLogger(RessourceService.class);

    private final RessourceRepository ressourceRepository;
    private final UserClient userClient;

    public RessourceService(RessourceRepository ressourceRepository, UserClient userClient) {
        this.ressourceRepository = ressourceRepository;
        this.userClient = userClient;
    }

    /** Règle : un moyen est toujours rattaché à une caserne qui existe dans le service User. */
    public Ressource recenser(RessourceRequest req) {
        verifierCaserne(req.uniteId());
        return ressourceRepository.save(new Ressource(req.type(), req.uniteId(), req.gouvernorat(),
                req.latitude(), req.longitude()));
    }

    /** Appel synchrone (OpenFeign) à User : caserne inconnue -> 404, User en panne -> 503. */
    private void verifierCaserne(Long uniteId) {
        try {
            UserClient.UniteDto caserne = userClient.unite(uniteId);
            log.info("Caserne vérifiée auprès de User (OpenFeign) : {}", caserne);
        } catch (FeignException.NotFound e) {
            throw ApiException.notFound("CASERNE_INCONNUE", "Aucune caserne avec l'id " + uniteId);
        } catch (FeignException e) {
            log.warn("Service User indisponible : {}", e.getMessage());
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "USER_INDISPONIBLE",
                    "Impossible de vérifier la caserne, réessayer plus tard");
        }
    }

    @Transactional(readOnly = true)
    public List<Ressource> lister(String gouvernorat, StatutRessource statut) {
        if (gouvernorat != null && statut != null) {
            return ressourceRepository.findByGouvernoratAndStatut(gouvernorat, statut);
        }
        if (gouvernorat != null) {
            return ressourceRepository.findByGouvernorat(gouvernorat);
        }
        if (statut != null) {
            return ressourceRepository.findByStatut(statut);
        }
        return ressourceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Ressource trouver(Long id) {
        return ressourceRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("RESSOURCE_INCONNUE", "Aucun moyen avec l'id " + id));
    }

    /**
     * Règles : un moyen RESERVEE ne part pas en maintenance (409) ;
     * le statut RESERVEE ne s'obtient que par une réservation (409).
     */
    @Transactional
    public Ressource changerStatut(Long id, StatutRessource nouveau) {
        Ressource r = trouver(id);
        if (nouveau == StatutRessource.RESERVEE) {
            throw ApiException.conflict("TRANSITION_INVALIDE",
                    "Utiliser POST /api/ressources/reservations pour réserver un moyen");
        }
        if (r.getStatut() == StatutRessource.RESERVEE) {
            throw ApiException.conflict("RESSOURCE_DEJA_RESERVEE",
                    "Le moyen " + id + " est engagé sur un incident : le libérer d'abord");
        }
        r.setStatut(nouveau);
        return r;
    }
}
