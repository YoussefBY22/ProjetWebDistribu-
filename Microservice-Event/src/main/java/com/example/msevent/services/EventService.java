package com.example.msevent.services;

import com.example.msevent.config.RabbitMQProducerConfig;
import com.example.msevent.client.InfrastructureClient;
import com.example.msevent.dto.EventMessageDTO;
import com.example.msevent.dto.EventStatisticsDTO;
import com.example.msevent.dto.InfrastructureAvailabilityDTO;
import com.example.msevent.dto.InfrastructureDTO;
import com.example.msevent.entites.Event;
import com.example.msevent.repositories.EventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service EventService implémente IEventService.
 * C'est ici que se trouve toute la logique métier de gestion des événements.
 *
 * @Service indique à Spring que c'est un service géré par le conteneur Spring.
 */
@Service
public class EventService implements IEventService {

    private static final Logger logger = LoggerFactory.getLogger(EventService.class);

    @Autowired
    private EventRepository eventRepository;

    /**
     * RabbitTemplate - Template pour envoyer les messages asynchrones via RabbitMQ
     *
     * Utilisé pour publier les messages EventMessageDTO vers le microservice EquipementMicroservice.
     * Configuré dans RabbitMQProducerConfig.
     */
    @Autowired(required = false)
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private InfrastructureClient infrastructureClient;

    /**
     * Crée un nouvel événement avec validation des dates
     */
    @Override
    public Event createEvent(Event event) {
        // Validation : la date de début doit être avant la date de fin
        if (event.getStartDate().isAfter(event.getEndDate())) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }

        // Initialiser le nombre de participants à 0
        event.setCurrentParticipants(0);
        event.setStatus("UPCOMING");
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());

        Event savedEvent = eventRepository.save(event);

        // Publier un message asynchrone vers le microservice EquipementMicroservice
        publishEventMessage(savedEvent, "CREATED");

        return savedEvent;
    }

    /**
     * Récupère un événement par son ID
     */
    @Override
    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    /**
     * Récupère tous les événements de la base de données
     */
    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    /**
     * Modifie un événement existant
     */
    @Override
    public Event updateEvent(Long id, Event eventDetails) {
        Optional<Event> eventOpt = eventRepository.findById(id);

        if (eventOpt.isEmpty()) {
            throw new RuntimeException("Événement non trouvé avec l'ID: " + id);
        }

        Event event = eventOpt.get();

        // Mise à jour des dates si elles sont fournies.
        // Si l'ordre est inversé, on ne bloque pas l'édition: on conserve les dates existantes.
        if (eventDetails.getStartDate() != null && eventDetails.getEndDate() != null) {
            if (eventDetails.getStartDate().isAfter(eventDetails.getEndDate())) {
                logger.warn("Dates invalides pour l'événement {}: startDate après endDate. Mise à jour ignorée.", id);
            } else {
                event.setStartDate(eventDetails.getStartDate());
                event.setEndDate(eventDetails.getEndDate());
            }
        }

        // Mise à jour des autres champs
        if (eventDetails.getName() != null && !eventDetails.getName().isEmpty()) {
            event.setName(eventDetails.getName());
        }
        if (eventDetails.getDescription() != null && !eventDetails.getDescription().isEmpty()) {
            event.setDescription(eventDetails.getDescription());
        }
        if (eventDetails.getImage() != null && !eventDetails.getImage().isEmpty()) {
            event.setImage(eventDetails.getImage());
        }
        if (eventDetails.getMaxParticipants() != null) {
            if (eventDetails.getMaxParticipants() <= 0) {
                logger.warn("Nombre de participants invalide pour l'événement {}. Valeur ignorée.", id);
            } else {
                event.setMaxParticipants(eventDetails.getMaxParticipants());
            }
        }
        if (eventDetails.getLocation() != null && !eventDetails.getLocation().isEmpty()) {
            event.setLocation(eventDetails.getLocation());
        }
        if (eventDetails.getRating() != null) {
            event.setRating(eventDetails.getRating());
        }
        if (eventDetails.getStatus() != null && !eventDetails.getStatus().isEmpty()) {
            event.setStatus(eventDetails.getStatus());
        }

        event.setUpdatedAt(LocalDateTime.now());
        Event updatedEvent = eventRepository.save(event);

        // Publier un message asynchrone vers le microservice EquipementMicroservice
        publishEventMessage(updatedEvent, "UPDATED");

        return updatedEvent;
    }

    /**
     * Supprime un événement
     */
    @Override
    public boolean deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new RuntimeException("Événement non trouvé avec l'ID: " + id);
        }

        // Récupérer l'événement avant suppression pour la publication
        Optional<Event> eventOpt = eventRepository.findById(id);

        eventRepository.deleteById(id);

        // Publier un message asynchrone vers le microservice EquipementMicroservice
        // On utilise le contenu de l'événement avant suppression
        if (eventOpt.isPresent()) {
            publishEventMessage(eventOpt.get(), "DELETED");
        }

        return true;
    }

    /**
     * Recherche intelligente : cherche les événements qui correspondent au texte
     */
    @Override
    public List<Event> searchEvents(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            return eventRepository.findAll();
        }
        return eventRepository.searchByText(searchText.trim());
    }

    /**
     * Retourne les statistiques sur les événements
     */
    @Override
    public EventStatisticsDTO getStatistics() {
        Long totalEvents = eventRepository.count();
        Long upcomingEvents = eventRepository.countByStatus("UPCOMING");
        Long ongoingEvents = eventRepository.countByStatus("ONGOING");
        Long finishedEvents = eventRepository.countByStatus("FINISHED");
        Long cancelledEvents = eventRepository.countByStatus("CANCELLED");

        // Calculer la moyenne des participants et des ratings
        List<Event> allEvents = eventRepository.findAll();

        Double averageParticipants = allEvents.isEmpty() ? 0.0 :
                allEvents.stream()
                        .mapToInt(Event::getCurrentParticipants)
                        .average()
                        .orElse(0.0);

        Double averageRating = allEvents.isEmpty() ? 0.0 :
                allEvents.stream()
                        .mapToDouble(Event::getRating)
                        .average()
                        .orElse(0.0);

        return new EventStatisticsDTO(totalEvents, upcomingEvents, ongoingEvents,
                finishedEvents, cancelledEvents, averageParticipants, averageRating);
    }

    /**
     * Récupère les événements avec un status spécifique
     */
    @Override
    public List<Event> getEventsByStatus(String status) {
        return eventRepository.findByStatus(status);
    }

    /**
     * Ajoute un participant à un événement
     */
    @Override
    public Event addParticipant(Long eventId) {
        Optional<Event> eventOpt = eventRepository.findById(eventId);

        if (eventOpt.isEmpty()) {
            throw new RuntimeException("Événement non trouvé avec l'ID: " + eventId);
        }

        Event event = eventOpt.get();

        // Vérifier si l'événement n'est pas plein
        if (event.getCurrentParticipants() >= event.getMaxParticipants()) {
            throw new IllegalArgumentException("L'événement est complet");
        }

        event.setCurrentParticipants(event.getCurrentParticipants() + 1);
        event.setUpdatedAt(LocalDateTime.now());

        return eventRepository.save(event);
    }

    /**
     * Retire un participant d'un événement
     */
    @Override
    public Event removeParticipant(Long eventId) {
        Optional<Event> eventOpt = eventRepository.findById(eventId);

        if (eventOpt.isEmpty()) {
            throw new RuntimeException("Événement non trouvé avec l'ID: " + eventId);
        }

        Event event = eventOpt.get();

        // Vérifier qu'il y a au moins un participant
        if (event.getCurrentParticipants() <= 0) {
            throw new IllegalArgumentException("L'événement n'a pas de participant à retirer");
        }

        event.setCurrentParticipants(event.getCurrentParticipants() - 1);
        event.setUpdatedAt(LocalDateTime.now());

        return eventRepository.save(event);
    }

    @Override
    public Event assignInfrastructure(Long eventId, Long infrastructureId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement non trouvé avec l'ID: " + eventId));
        Long previousInfrastructureId = event.getInfrastructureId();
        String previousInfrastructureName = event.getInfrastructureName();

        InfrastructureDTO infrastructure = infrastructureClient.getInfrastructureById(infrastructureId);
        if (infrastructure == null || infrastructure.getId() == null) {
            throw new RuntimeException("Infrastructure non trouvée avec l'ID: " + infrastructureId);
        }

        Optional<Event> infrastructureAlreadyAssigned = eventRepository.findFirstByInfrastructureIdAndIdNot(infrastructureId, eventId);
        if (infrastructureAlreadyAssigned.isPresent()) {
            throw new IllegalArgumentException("Infrastructure déjà affectée à l'événement: " +
                    infrastructureAlreadyAssigned.get().getName());
        }

        event.setInfrastructureId(infrastructure.getId());
        event.setInfrastructureName(infrastructure.getName());
        event.setInfrastructureImageUrl(extractInfrastructureImage(infrastructure));
        event.setUpdatedAt(LocalDateTime.now());
        Event saved = eventRepository.save(event);

        if (previousInfrastructureId != null && !previousInfrastructureId.equals(infrastructureId)) {
            publishInfrastructureAssignmentMessage(saved, "INFRASTRUCTURE_CHANGED",
                    "Infrastructure changée de '" + previousInfrastructureName + "' vers '" + infrastructure.getName() + "'");
        } else {
            publishInfrastructureAssignmentMessage(saved, "INFRASTRUCTURE_ASSIGNED",
                    "Infrastructure '" + infrastructure.getName() + "' affectée à l'événement");
        }

        return saved;
    }

    @Override
    public Event removeInfrastructureAssignment(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement non trouvé avec l'ID: " + eventId));
        String removedInfrastructureName = event.getInfrastructureName();
        if (event.getInfrastructureId() == null) {
            throw new IllegalArgumentException("Aucune infrastructure affectée à cet événement");
        }

        event.setInfrastructureId(null);
        event.setInfrastructureName(null);
        event.setInfrastructureImageUrl(null);
        event.setUpdatedAt(LocalDateTime.now());
        Event saved = eventRepository.save(event);
        publishInfrastructureAssignmentMessage(saved, "INFRASTRUCTURE_UNASSIGNED",
                "Infrastructure '" + removedInfrastructureName + "' désaffectée de l'événement");

        return saved;
    }

    @Override
    public List<InfrastructureDTO> getAllInfrastructures() {
        return infrastructureClient.getAllInfrastructures();
    }

    @Override
    public InfrastructureDTO getInfrastructureById(Long infrastructureId) {
        return infrastructureClient.getInfrastructureById(infrastructureId);
    }

    @Override
    public List<InfrastructureAvailabilityDTO> getInfrastructureAvailabilityForEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Événement non trouvé avec l'ID: " + eventId));

        return infrastructureClient.getAllInfrastructures()
                .stream()
                .map(infrastructure -> {
                    InfrastructureAvailabilityDTO item = new InfrastructureAvailabilityDTO();
                    item.setInfrastructure(infrastructure);
                    boolean assignedToCurrentEvent = event.getInfrastructureId() != null &&
                            event.getInfrastructureId().equals(infrastructure.getId());
                    item.setAssignedToCurrentEvent(assignedToCurrentEvent);

                    Optional<Event> assignedToOtherEvent = eventRepository.findFirstByInfrastructureIdAndIdNot(
                            infrastructure.getId(), eventId
                    );
                    boolean available = !assignedToOtherEvent.isPresent() && !assignedToCurrentEvent;
                    item.setAvailable(available);
                    if (assignedToCurrentEvent) {
                        item.setAssignedEventId(event.getId());
                        item.setAssignedEventName(event.getName());
                    } else if (assignedToOtherEvent.isPresent()) {
                        Event assignedEvent = assignedToOtherEvent.get();
                        item.setAssignedEventId(assignedEvent.getId());
                        item.setAssignedEventName(assignedEvent.getName());
                    }
                    return item;
                })
                .collect(Collectors.toList());
    }

    // ========================================================
    // LOGIQUE RABBITMQ - PUBLICATION DES MESSAGES
    // ========================================================

    /**
     * publishEventMessage() - Publie un message d'événement via RabbitMQ
     *
     * Cette méthode est appelée à chaque fois qu'un événement est créé, modifié ou supprimé.
     * Elle envoie un message asynchrone vers le microservice EquipementMicroservice
     * pour que ce dernier soit informé des changements.
     *
     * Paramètres :
     * - event : l'entité Event contenant les informations de l'événement
     * - actionType : type d'action ("CREATED", "UPDATED", "DELETED")
     *
     * RabbitTemplate confère les détails :
     * - Convertit l'EventMessageDTO en JSON (via Jackson2JsonMessageConverter)
     * - L'envoie vers l'exchange configuré dans RabbitMQProducerConfig
     * - Applique la routing key"event.equipement.*"
     * - Le message est routé vers la queue "equipement-event-queue" via le Binding
     *
     * Gestion d'erreur :
     * - Si RabbitMQ n'est pas disponible, une exception sera levée
     * - On log l'erreur mais on ne la propage pas (pour ne pas casser la création d'événement)
     */
    private void publishEventMessage(Event event, String actionType) {
        try {
            if (rabbitTemplate == null) {
                logger.warn("⚠️ RabbitTemplate n'est pas disponible. Message non envoyé.");
                return;
            }

            // Créer le DTO de message
            EventMessageDTO message = new EventMessageDTO();
            message.setEventId(event.getId());
            message.setEventName(event.getName());
            message.setActionType(actionType);
            message.setEventDescription(event.getDescription());
            message.setMaxParticipants(event.getMaxParticipants());
            message.setStartDate(event.getStartDate());
            message.setEndDate(event.getEndDate());
            message.setLocation(event.getLocation());
            message.setStatus(event.getStatus());
            message.setDetails("Événement " + actionType.toLowerCase() + " via RabbitMQ");

            // Envoyer le message via RabbitTemplate
            // convertAndSend() :
            // - Prend l'objet message
            // - Le convertit en JSON via Jackson2JsonMessageConverter
            // - L'envoie vers l'exchange configuré
            rabbitTemplate.convertAndSend("event.equipement.notification", message);

            logger.info("✉️ Message RabbitMQ publié avec succès");
            logger.info("   Action: {}", actionType);
            logger.info("   Event ID: {}", event.getId());
            logger.info("   Event: {}", event.getName());

        } catch (Exception e) {
            logger.error("✗ Erreur lors de la publication du message RabbitMQ", e);
            // On ne propage pas l'erreur pour ne pas impacter la création d'événement
            // Dans une implémentation réelle, on pourrait logger à une queue d'erreur (DLQ)
        }
    }

    private String extractInfrastructureImage(InfrastructureDTO infrastructure) {
        if (infrastructure.getImages() == null || infrastructure.getImages().isEmpty()) {
            return null;
        }
        return infrastructure.getImages().get(0).getUrl();
    }

    private void publishInfrastructureAssignmentMessage(Event event, String actionType, String details) {
        try {
            if (rabbitTemplate == null) {
                logger.warn("⚠️ RabbitTemplate n'est pas disponible. Message infrastructure non envoyé.");
                return;
            }
            EventMessageDTO message = new EventMessageDTO();
            message.setEventId(event.getId());
            message.setEventName(event.getName());
            message.setActionType(actionType);
            message.setEventDescription(event.getDescription());
            message.setMaxParticipants(event.getMaxParticipants());
            message.setStartDate(event.getStartDate());
            message.setEndDate(event.getEndDate());
            message.setLocation(event.getLocation());
            message.setStatus(event.getStatus());
            message.setDetails(details);

            rabbitTemplate.convertAndSend("event.equipement.notification", message);
            logger.info("✉️ Message RabbitMQ infrastructure publié: {} (eventId={})", actionType, event.getId());
        } catch (Exception e) {
            logger.error("✗ Erreur publication RabbitMQ (infrastructure assignment)", e);
        }
    }
}
