package com.example.demo.services;

import com.example.demo.dto.ReclamationDto;
import com.example.demo.dto.ReclamationRequestDto;
import com.example.demo.feign.ReclamationServiceClient;
import com.example.demo.messaging.ReclamationMessageSender;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SalleReclamationService {

    private final ReclamationServiceClient reclamationServiceClient;
    private final ReclamationMessageSender messageSender;

    public List<ReclamationDto> getReclamationsForSalleUsingFeign(Long salleId) {
        log.info("Getting reclamations for salle {} using OpenFeign", salleId);
        try {
            return reclamationServiceClient.getReclamationsBySalleId(salleId);
        } catch (Exception e) {
            log.error("Error getting reclamations via Feign for salle {}: {}", salleId, e.getMessage());
            throw new RuntimeException("Failed to get reclamations via OpenFeign", e);
        }
    }

    public ReclamationDto createReclamationUsingFeign(ReclamationDto reclamation) {
        log.info("Creating reclamation using OpenFeign: {}", reclamation);
        try {
            ReclamationRequestDto request = new ReclamationRequestDto(
                    reclamation.getTitle(),
                    reclamation.getDescription(),
                    reclamation.getClientId(),
                    reclamation.getPriority()
            );

            if (reclamation.getSalleId() != null) {
                return reclamationServiceClient.createReclamationForSalle(reclamation.getSalleId(), request);
            } else {
                return reclamationServiceClient.createReclamation(request);
            }
        } catch (Exception e) {
            log.error("Error creating reclamation via Feign: {}", e.getMessage());
            throw new RuntimeException("Failed to create reclamation via OpenFeign", e);
        }
    }

    public void createReclamationUsingRabbitMQ(ReclamationDto reclamation) {
        log.info("Creating reclamation using RabbitMQ: {}", reclamation);
        try {
            messageSender.sendReclamationCreated(reclamation);
        } catch (Exception e) {
            log.error("Error sending reclamation via RabbitMQ: {}", e.getMessage());
            throw new RuntimeException("Failed to send reclamation via RabbitMQ", e);
        }
    }

    public void requestSalleInformationUsingRabbitMQ(Long salleId, String message) {
        log.info("Requesting salle information using RabbitMQ for salle {}", salleId);
        try {
            messageSender.sendSalleReclamationRequest(salleId, message);
        } catch (Exception e) {
            log.error("Error sending salle request via RabbitMQ: {}", e.getMessage());
            throw new RuntimeException("Failed to send salle request via RabbitMQ", e);
        }
    }
}
