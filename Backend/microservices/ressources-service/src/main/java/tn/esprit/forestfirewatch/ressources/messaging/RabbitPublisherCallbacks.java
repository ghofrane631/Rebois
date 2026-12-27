package tn.esprit.forestfirewatch.ressources.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.amqp.RabbitTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Fiabilité côté producteur (atelier RabbitMQ) :
 *  - publisher confirm : RabbitMQ confirme (ack) ou refuse (nack) la prise en charge de chaque message ;
 *  - publisher return  : l'exchange a reçu le message mais aucune queue n'y est liée (mandatory = true).
 * On journalise sans jamais faire échouer la requête HTTP de l'utilisateur.
 */
@Configuration
public class RabbitPublisherCallbacks {

    private static final Logger log = LoggerFactory.getLogger(RabbitPublisherCallbacks.class);

    @Bean
    RabbitTemplateCustomizer callbacksDeFiabilite() {
        return template -> {
            template.setConfirmCallback((correlation, ack, cause) -> {
                String id = correlation != null ? correlation.getId() : "?";
                if (ack) {
                    log.debug("RabbitMQ a confirmé l'événement {}", id);
                } else {
                    log.error("RabbitMQ n'a PAS confirmé l'événement {} : {}", id, cause);
                }
            });
            template.setReturnsCallback(returned -> log.warn(
                    "Événement non routable (aucune queue liée à '{}') : {}",
                    returned.getRoutingKey(), returned.getReplyText()));
        };
    }
}
