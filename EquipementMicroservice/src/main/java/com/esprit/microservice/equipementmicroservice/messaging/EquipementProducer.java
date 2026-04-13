package com.esprit.microservice.equipementmicroservice.messaging;


import com.esprit.microservice.equipementmicroservice.config.RabbitMQConfig;
import com.esprit.microservice.equipementmicroservice.entites.EquipementStatusEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class EquipementProducer {

    private final RabbitTemplate rabbitTemplate;
    private static final Logger log = LoggerFactory.getLogger(EquipementProducer.class);

    public EquipementProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendEquipementStatus(EquipementStatusEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EQUIPEMENT_STATUS_QUEUE, event);
            log.info("Event envoyé à RabbitMQ : idEquipement={}, etat={}",
                    event.getIdEquipement(), event.getEtat());
        } catch (AmqpException e) {
            log.error("Erreur lors de l'envoi du message RabbitMQ", e);
            throw e;
        }
    }
}
