package tn.esprit.reclamation.service;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.reclamation.config.RabbitMqConfig;
import tn.esprit.reclamation.domain.Reclamation;
import tn.esprit.reclamation.domain.ReclamationPriority;
import tn.esprit.reclamation.domain.ReclamationStatus;
import tn.esprit.reclamation.dto.ReclamationRequest;
import tn.esprit.reclamation.feign.ClientProfileResponse;
import tn.esprit.reclamation.feign.NotificationServiceClient;
import tn.esprit.reclamation.messaging.ReclamationResolvedEvent;
import tn.esprit.reclamation.repository.ReclamationRepository;

import java.time.Instant;
import java.util.List;

@Service
public class ReclamationService {

    private final ReclamationRepository reclamationRepository;
    private final NotificationServiceClient notificationServiceClient;
    private final RabbitTemplate rabbitTemplate;

    public ReclamationService(
            ReclamationRepository reclamationRepository,
            NotificationServiceClient notificationServiceClient,
            RabbitTemplate rabbitTemplate
    ) {
        this.reclamationRepository = reclamationRepository;
        this.notificationServiceClient = notificationServiceClient;
        this.rabbitTemplate = rabbitTemplate;
    }

    public List<Reclamation> findAll() {
        return reclamationRepository.findAll();
    }

    public Reclamation findById(Long id) {
        return reclamationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réclamation introuvable"));
    }

    @Transactional
    public Reclamation create(ReclamationRequest request) {
        // Skip client validation for now since notification-service doesn't exist
        // ClientProfileResponse client = notificationServiceClient.getClientById(request.clientId());
        // if (client == null || !client.active()) {
        //     throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client invalide ou inactif");
        // }

        Reclamation reclamation = new Reclamation();
        reclamation.setTitle(request.title());
        reclamation.setDescription(request.description());
        reclamation.setClientId(request.clientId());
        reclamation.setPriority(request.priority() == null ? ReclamationPriority.MEDIUM : request.priority());
        reclamation.setStatus(ReclamationStatus.OPEN);
        return reclamationRepository.save(reclamation);
    }

    @Transactional
    public Reclamation update(Long id, ReclamationRequest request) {
        Reclamation existing = findById(id);
        existing.setTitle(request.title());
        existing.setDescription(request.description());
        existing.setClientId(request.clientId());
        existing.setPriority(request.priority() == null ? existing.getPriority() : request.priority());
        return reclamationRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Reclamation existing = findById(id);
        reclamationRepository.delete(existing);
    }

    @Transactional
    public Reclamation assignAgent(Long id, String agent) {
        Reclamation existing = findById(id);
        existing.setAssignedAgent(agent);
        if (existing.getStatus() == ReclamationStatus.OPEN) {
            existing.setStatus(ReclamationStatus.IN_PROGRESS);
        }
        return reclamationRepository.save(existing);
    }

    @Transactional
    public Reclamation changeStatus(Long id, ReclamationStatus status) {
        Reclamation existing = findById(id);
        existing.setStatus(status);
        Reclamation saved = reclamationRepository.save(existing);

        if (status == ReclamationStatus.RESOLVED) {
            // Skip notification for now since notification-service doesn't exist
            // ClientProfileResponse client = notificationServiceClient.getClientById(saved.getClientId());
            ReclamationResolvedEvent event = new ReclamationResolvedEvent(
                    saved.getId(),
                    saved.getClientId(),
                    "client@example.com", // Default email since notification service doesn't exist
                    saved.getTitle(),
                    Instant.now()
            );
            rabbitTemplate.convertAndSend(
                    RabbitMqConfig.RECLAMATION_EXCHANGE,
                    RabbitMqConfig.RECLAMATION_ROUTING_KEY,
                    event
            );
        }

        return saved;
    }

    @Transactional
    public Reclamation escalatePriority(Long id) {
        Reclamation existing = findById(id);
        ReclamationPriority current = existing.getPriority();
        ReclamationPriority next = switch (current) {
            case LOW -> ReclamationPriority.MEDIUM;
            case MEDIUM -> ReclamationPriority.HIGH;
            case HIGH, CRITICAL -> ReclamationPriority.CRITICAL;
        };
        existing.setPriority(next);
        return reclamationRepository.save(existing);
    }

    // ========== SALLE-RELATED METHODS ==========
    
    /**
     * Find all reclamations for a specific salle
     */
    public List<Reclamation> findBySalleId(Long salleId) {
        return reclamationRepository.findBySalleId(salleId);
    }

    /**
     * Create a reclamation for a specific salle
     */
    @Transactional
    public Reclamation createForSalle(Long salleId, ReclamationRequest request) {
        // Skip client validation for now since notification-service doesn't exist
        // ClientProfileResponse client = notificationServiceClient.getClientById(request.clientId());
        // if (client == null || !client.active()) {
        //     throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client invalide ou inactif");
        // }

        Reclamation reclamation = new Reclamation();
        reclamation.setTitle(request.title());
        reclamation.setDescription(request.description());
        reclamation.setClientId(request.clientId());
        reclamation.setSalleId(salleId);
        reclamation.setPriority(request.priority() == null ? ReclamationPriority.MEDIUM : request.priority());
        reclamation.setStatus(ReclamationStatus.OPEN);
        return reclamationRepository.save(reclamation);
    }
}
