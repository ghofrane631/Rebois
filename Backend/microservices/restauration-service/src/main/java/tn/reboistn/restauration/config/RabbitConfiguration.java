package tn.reboistn.restauration.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Exchange commun ffw.events ; un message en échec après 3 essais part dans restauration.dlq. */
@Configuration
public class RabbitConfiguration {

    private static final String DLQ = "restauration.dlq";

    @Bean
    TopicExchange forestEventsExchange(@Value("${app.events.exchange}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    DirectExchange deadLetterExchange(@Value("${app.events.dead-letter-exchange}") String name) {
        return new DirectExchange(name, true, false);
    }

    @Bean
    Queue deadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(DLQ);
    }

    @Bean
    Queue interventionTermineeQueue(@Value("${app.events.intervention-terminee-queue}") String queueName,
                                    @Value("${app.events.dead-letter-exchange}") String dlx) {
        return QueueBuilder.durable(queueName).deadLetterExchange(dlx).deadLetterRoutingKey(DLQ).build();
    }

    @Bean
    Binding interventionTermineeBinding(Queue interventionTermineeQueue,
                                        TopicExchange forestEventsExchange,
                                        @Value("${app.events.intervention-terminee-routing-key}") String routingKey) {
        return BindingBuilder.bind(interventionTermineeQueue).to(forestEventsExchange).with(routingKey);
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                  Jackson2JsonMessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter);
        template.setMandatory(true);
        return template;
    }
}
