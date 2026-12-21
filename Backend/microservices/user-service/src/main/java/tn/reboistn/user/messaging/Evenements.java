package tn.reboistn.user.messaging;

import java.util.List;

public final class Evenements {

    private Evenements() {
    }

    public static final String RK_UTILISATEUR_CREE = "utilisateur.cree";

    /** Publié à la création d'un profil (consommé par Coordination : abonnement par défaut à sa zone). */
    public record UtilisateurCree(String eventId, String userId, String role, String gouvernorat, List<String> zones) {
    }
}
