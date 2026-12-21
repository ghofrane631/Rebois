package com.reboistn.foretservice.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Exchange commun ffw.events ; un message en échec après 3 essais part dans foret.dlq. */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "ffw.events";
    public static final String DLX = "ffw.events.dlx";
    public static final String DLQ = "foret.dlq";
    public static final String Q_INTERVENTION_TERMINEE = "foret.intervention-terminee";
    public static final String Q_ZONE_RESTAUREE = "foret.zone-restauree";

    @Bean
    TopicExchange evenementsExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX, true, false);
    }

    @Bean
    Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DLQ);
    }

    @Bean
    Queue interventionTermineeQueue() {
        return QueueBuilder.durable(Q_INTERVENTION_TERMINEE).deadLetterExchange(DLX).deadLetterRoutingKey(DLQ).build();
    }

    @Bean
    Queue zoneRestaureeQueue() {
        return QueueBuilder.durable(Q_ZONE_RESTAUREE).deadLetterExchange(DLX).deadLetterRoutingKey(DLQ).build();
    }

    @Bean
    Binding interventionTermineeBinding() {
        return BindingBuilder.bind(interventionTermineeQueue()).to(evenementsExchange())
                .with(Evenements.RK_INTERVENTION_TERMINEE);
    }

    @Bean
    Binding zoneRestaureeBinding() {
        return BindingBuilder.bind(zoneRestaureeQueue()).to(evenementsExchange()).with(Evenements.RK_ZONE_RESTAUREE);
    }

    /** JSON <-> record Java, d'après le type du paramètre du listener. */
    @Bean
    MessageConverter jsonMessageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        converter.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        return converter;
    }
}
