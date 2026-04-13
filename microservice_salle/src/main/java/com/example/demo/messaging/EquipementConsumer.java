package com.example.demo.messaging;


import com.example.demo.config.RabbitMQConfig;
import com.example.demo.entities.EquipementStatusEvent;
import com.example.demo.services.SalleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class EquipementConsumer {

    private final SalleService salleService;
    private static final Logger log = LoggerFactory.getLogger(EquipementConsumer.class);

    public EquipementConsumer(SalleService salleService) {
        this.salleService = salleService;
    }

    @RabbitListener(
            queues = RabbitMQConfig.EQUIPEMENT_STATUS_QUEUE,
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void receiveEquipementStatus(EquipementStatusEvent event) {
        log.info("Event reçu depuis RabbitMQ : idEquipement={}, etat={}",
                event.getIdEquipement(), event.getEtat());

        salleService.handleEquipementStatus(event);
    }
}
