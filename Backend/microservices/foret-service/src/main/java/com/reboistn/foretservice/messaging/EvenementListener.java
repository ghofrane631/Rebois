package com.reboistn.foretservice.messaging;

import com.reboistn.foretservice.service.SecteurService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consommateurs RabbitMQ : la logique (et l'idempotence) est dans SecteurService. */
@Component
@RequiredArgsConstructor
public class EvenementListener {

    private final SecteurService secteurService;

    @RabbitListener(queues = RabbitConfig.Q_INTERVENTION_TERMINEE)
    public void interventionTerminee(Evenements.InterventionTerminee evenement) {
        secteurService.surInterventionTerminee(evenement);
    }

    @RabbitListener(queues = RabbitConfig.Q_ZONE_RESTAUREE)
    public void zoneRestauree(Evenements.ZoneRestauree evenement) {
        secteurService.surZoneRestauree(evenement);
    }
}
