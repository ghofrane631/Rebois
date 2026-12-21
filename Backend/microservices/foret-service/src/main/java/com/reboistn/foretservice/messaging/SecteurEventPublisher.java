package com.reboistn.foretservice.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/** Publie SecteurCree uniquement après le commit de la création du secteur. */
@Slf4j
@Component
@RequiredArgsConstructor
public class SecteurEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publier(Evenements.SecteurCree evenement) {
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, Evenements.RK_SECTEUR_CREE, evenement);
            log.info("SecteurCree publié : secteur {}", evenement.secteurId());
        } catch (Exception e) {
            // Le secteur est déjà en base : on journalise sans casser la réponse HTTP.
            log.error("Échec de publication SecteurCree (secteur {}) : {}", evenement.secteurId(), e.getMessage());
        }
    }
}
