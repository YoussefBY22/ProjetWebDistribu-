package com.example.demo.messaging;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.dto.ReclamationDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReclamationMessageSender {

    private final RabbitTemplate rabbitTemplate;

    public void sendReclamationCreated(ReclamationDto reclamation) {
        log.info("Sending reclamation created message: {}", reclamation);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SALLE_RECLAMATION_ROUTING_KEY,
                reclamation
        );
    }

    public void sendSalleReclamationRequest(Long salleId, String message) {
        ReclamationDto request = new ReclamationDto();
        request.setSalleId(salleId);
        request.setTitle("Salle Information Request");
        request.setDescription(message);

        log.info("Sending salle reclamation request: {}", request);
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.SALLE_RECLAMATION_ROUTING_KEY,
                request
        );
    }
}
