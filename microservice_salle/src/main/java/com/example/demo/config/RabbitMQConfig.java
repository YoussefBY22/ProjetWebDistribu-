package com.example.demo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.beans.factory.annotation.Qualifier;


@Configuration
public class RabbitMQConfig {

    public static final String EQUIPEMENT_STATUS_QUEUE = "equipementStatusQueue";

    public static final String EXCHANGE = "salle.exchange";
    public static final String QUEUE = "infra.salle.queue";
    public static final String ROUTING_KEY = "salle.created";
    public static final String RECLAMATION_QUEUE = "reclamation.queue";
    public static final String SALLE_RECLAMATION_ROUTING_KEY = "salle.reclamation";

    @Bean
    public Queue equipementStatusQueue() {
        return new Queue(EQUIPEMENT_STATUS_QUEUE, true);
    }

    @Bean
    public Queue infraSalleQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Queue reclamationQueue() {
        return new Queue(RECLAMATION_QUEUE, true);
    }

    @Bean
    public TopicExchange salleExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Binding salleBinding(
            @Qualifier("infraSalleQueue") Queue infraSalleQueue,
            @Qualifier("salleExchange") TopicExchange salleExchange) {
        return BindingBuilder.bind(infraSalleQueue)
                .to(salleExchange)
                .with(ROUTING_KEY);
    }

        @Bean
        public Binding reclamationBinding(
            @Qualifier("reclamationQueue") Queue reclamationQueue,
            @Qualifier("salleExchange") TopicExchange salleExchange) {
        return BindingBuilder.bind(reclamationQueue)
            .to(salleExchange)
            .with(SALLE_RECLAMATION_ROUTING_KEY);
        }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter converter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        return rabbitTemplate;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory cf,
            MessageConverter converter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(cf);
        factory.setMessageConverter(converter);
        factory.setConcurrentConsumers(1);
        factory.setMaxConcurrentConsumers(3);
        return factory;
    }
}