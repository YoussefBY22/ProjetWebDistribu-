package com.example.msevent.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQProducerConfig - Configuration RabbitMQ côté Producteur (MSEvent)
 *
 * Cette classe configure RabbitMQ pour le microservice Event qui agit comme PRODUCTEUR.
 *
 * Remarques techniques importantes :
 * 1. Le producteur Ne Déclare PAS la queue (contrairement au consommateur)
 * 2. Le producteur envoie uniquement les messages dans l'exchange
 * 3. Si la queue n'existe pas, l'envoi du message échouera
 * 4. Le consommateur (EquipementMicroservice) est responsable de déclarer la queue
 *
 * Flow RabbitMQ :
 * MSEvent (Producteur) → DirectExchange → RoutingKey → Queue
 *                ↓
 *    EquipementMicroservice (Consommateur) ← déclare la Queue
 */
@Configuration
public class RabbitMQProducerConfig {

    // ========================================================
    // Constantes RabbitMQ
    // ========================================================

    /**
     * Nom de l'exchange (point d'entrée pour les messages)
     */
    public static final String EVENT_EXCHANGE = "event-exchange";

    /**
     * Routing key pour les messages d'événement
     * Le consommateur doit utiliser la même routing key pour recevoir les messages
     */
    public static final String EVENT_ROUTING_KEY = "event.equipement.*";

    /**
     * Nom de la queue
     * NOTE: Le producteur ne déclare pas cette queue
     * C'est le consommateur qui la déclare
     */
    public static final String EQUIPEMENT_QUEUE = "equipement-event-queue";

    // ========================================================
    // Configuration de l'Exchange
    // ========================================================

    /**
     * Déclare un DirectExchange
     *
     * Un DirectExchange achemine les messages vers une queue basée sur une "routing key" exacte.
     * C'est le type le plus simple et approprié pour notre cas d'usage.
     *
     * Autres types possibles :
     * - TopicExchange : routing key avec wildcards (*, #)
     * - FanoutExchange : broadcast à toutes les queues liées
     * - HeadersExchange : routage basé sur les headers
     */
    @Bean
    public DirectExchange eventExchange() {
        // durable = true : l'exchange persiste après redémarrage du serveur
        // autoDelete = false : l'exchange n'est pas supprimé automatiquement
        return new DirectExchange(EVENT_EXCHANGE, true, false);
    }

    // ========================================================
    // Configuration du RabbitTemplate
    // ========================================================

    /**
     * Crée un RabbitTemplate pour envoyer les messages
     *
     * RabbitTemplate est la classe principale pour :
     * - Envoyer des messages dans une queue/exchange
     * - Recevoir des messages (mode synchrone)
     * - Gérer les conversions de type (sérialisation/désérialisation)
     *
     * Elle utilise ConnectionFactory pour se connecter à RabbitMQ.
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);

        /**
         * Important: Configurer le MessageConverter pour convertir Java objects en JSON
         * Sans cela, les messages sont envoyés en format sérialisé par défaut.
         */
        template.setMessageConverter(jackson2JsonMessageConverter());

        /**
         * Configure l'exchange par défaut pour ce template
         * Quand on appelle template.convertAndSend(object),
         * le message sera envoyé vers cet exchange.
         */
        template.setExchange(EVENT_EXCHANGE);

        /**
         * Configure la routing key par défaut (optionnel)
         * Elle peut être surchargée à l'envoi.
         */
        template.setRoutingKey(EVENT_ROUTING_KEY);

        return template;
    }

    // ========================================================
    // Configuration du MessageConverter JSON
    // ========================================================

    /**
     * Jackson2JsonMessageConverter - Convertisseur JSON pour les messages AMQP
     *
     * Rôle :
     * - Convertit les objets Java (DTO) en JSON pour envoyer via RabbitMQ
     * - Convertit les messages JSON reçus en objets Java (côté consommateur)
     *
     * C'est le pont entre Java objects et format de transport RabbitMQ.
     *
     * Alternatives :
     * - SimpleMessageConverter (text/serialization par défaut)
     * - ProtobufMessageConverter (pour Protocol Buffers)
     * - ContentTypeDelegatingMessageConverter (multi-formats)
     */
    @Bean
    public org.springframework.amqp.support.converter.MessageConverter jackson2JsonMessageConverter() {
        return new org.springframework.amqp.support.converter.Jackson2JsonMessageConverter();
    }

}
