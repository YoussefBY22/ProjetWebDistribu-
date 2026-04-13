package tn.esprit.reclamation.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.reclamation.service.ReclamationService;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalleMessageListener {

    private final ReclamationService reclamationService;

    @RabbitListener(queues = "reclamation.queue")
    public void handleSalleReclamationMessage(Object message) {
        log.info("Received message from Salle service: {}", message);
        
        try {
            // Process the reclamation message
            // Add your business logic here
            log.info("Message processed successfully");
            
        } catch (Exception e) {
            log.error("Error processing message: {}", e.getMessage());
        }
    }
}