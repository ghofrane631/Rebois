package tn.esprit.forestfirewatch.ressources.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Appel SYNCHRONE vers le service User (trouvé par son nom dans Eureka) :
 * lire la caserne (Unite) à laquelle on rattache un moyen.
 */
@FeignClient(name = "user-service")
public interface UserClient {

    @GetMapping("/api/unites/{id}")
    UniteDto unite(@PathVariable("id") Long id);

    /** Partie de la réponse de User utile ici. */
    record UniteDto(Long id, String nom, String gouvernorat) {
    }
}
