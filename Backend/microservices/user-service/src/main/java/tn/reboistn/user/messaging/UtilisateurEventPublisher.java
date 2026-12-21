package tn.reboistn.user.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Publie UtilisateurCree uniquement après le commit de la création du profil. */
@Slf4j
@Component
@RequiredArgsConstructor
public class UtilisateurEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(Evenements.UtilisateurCree evenement) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, Evenements.RK_UTILISATEUR_CREE, evenement);
            log.info("UtilisateurCree publié : {}", evenement.userId());
        } catch (Exception e) {
            // Le profil est déjà en base : on journalise sans casser la réponse HTTP.
            log.error("Échec de publication UtilisateurCree ({}) : {}", evenement.userId(), e.getMessage());
        }
    }
}
