package tn.esprit.reclamation.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    public static final String RECLAMATION_EXCHANGE = "reclamation.exchange";
    public static final String RECLAMATION_QUEUE = "reclamation.resolved.queue";
    public static final String RECLAMATION_ROUTING_KEY = "reclamation.resolved";
    
    // Salle-related queues (ensure they exist)
    public static final String SALLE_EXCHANGE = "salle.exchange";
    public static final String SALLE_RECLAMATION_QUEUE = "reclamation.queue";
    public static final String SALLE_RECLAMATION_ROUTING_KEY = "salle.reclamation";

    @Bean
    public DirectExchange reclamationExchange() {
        return new DirectExchange(RECLAMATION_EXCHANGE);
    }

    @Bean
    public Queue reclamationQueue() {
        return QueueBuilder.durable(RECLAMATION_QUEUE).build();
    }

    @Bean
    public Binding reclamationBinding(Queue reclamationQueue, DirectExchange reclamationExchange) {
        return BindingBuilder.bind(reclamationQueue).to(reclamationExchange).with(RECLAMATION_ROUTING_KEY);
    }

    // Ensure Salle-related queues exist (to avoid startup errors)
    @Bean
    public TopicExchange salleExchange() {
        return new TopicExchange(SALLE_EXCHANGE);
    }

    @Bean
    public Queue salleReclamationQueue() {
        return QueueBuilder.durable(SALLE_RECLAMATION_QUEUE).build();
    }

    @Bean
    public Binding salleReclamationBinding() {
        return BindingBuilder
                .bind(salleReclamationQueue())
                .to(salleExchange())
                .with(SALLE_RECLAMATION_ROUTING_KEY);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
