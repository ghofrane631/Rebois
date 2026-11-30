package tn.esprit.forestfirewatch.ressources;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Service 5 de Forest Fire Watch : Ressources.
 * Recense les moyens de lutte de chaque caserne et gère leur disponibilité,
 * leur réservation et leur libération.
 */
@SpringBootApplication
public class RessourcesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(RessourcesServiceApplication.class, args);
    }
}
