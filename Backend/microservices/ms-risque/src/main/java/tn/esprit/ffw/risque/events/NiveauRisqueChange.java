package tn.esprit.ffw.risque.events;

import tn.esprit.ffw.risque.entity.NiveauRisque;
import java.time.LocalDateTime;

/**
 * Événement PUBLIÉ par ms-risque (clé risque.niveau.change), consommé par Ressources et Coordination de crise.
 * gouvernorat, latitude et longitude servent au pré-positionnement des moyens.
 */
public record NiveauRisqueChange(String eventId, Long secteurId, String gouvernorat, Double latitude, Double longitude,
                                 NiveauRisque ancienNiveau, NiveauRisque nouveauNiveau, int indice, String cause,
                                 LocalDateTime date) { }
