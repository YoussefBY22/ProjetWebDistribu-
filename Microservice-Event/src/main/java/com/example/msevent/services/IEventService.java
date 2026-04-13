package com.example.msevent.services;

import com.example.msevent.dto.EventStatisticsDTO;
import com.example.msevent.dto.InfrastructureAvailabilityDTO;
import com.example.msevent.dto.InfrastructureDTO;
import com.example.msevent.entites.Event;
import java.util.List;
import java.util.Optional;

/**
 * Interface IEventService définit les contrats (les signatures des méthodes)
 * que le service doit implémenter.
 * Cela permet une meilleure organisation et flexibilité du code.
 */
public interface IEventService {

    /**
     * Ajouter un nouvel événement
     */
    Event createEvent(Event event);

    /**
     * Récupérer un événement par son ID
     */
    Optional<Event> getEventById(Long id);

    /**
     * Récupérer tous les événements
     */
    List<Event> getAllEvents();

    /**
     * Modifier un événement
     */
    Event updateEvent(Long id, Event event);

    /**
     * Supprimer un événement
     */
    boolean deleteEvent(Long id);

    /**
     * Recherche intelligente d'événements
     */
    List<Event> searchEvents(String searchText);

    /**
     * Récupérer les statistiques sur les événements
     */
    EventStatisticsDTO getStatistics();

    /**
     * Récupérer les événements avec un status spécifique
     */
    List<Event> getEventsByStatus(String status);

    /**
     * Ajouter un participant à un événement
     */
    Event addParticipant(Long eventId);

    /**
     * Retirer un participant d'un événement
     */
    Event removeParticipant(Long eventId);

    Event assignInfrastructure(Long eventId, Long infrastructureId);

    Event removeInfrastructureAssignment(Long eventId);

    List<InfrastructureDTO> getAllInfrastructures();

    InfrastructureDTO getInfrastructureById(Long infrastructureId);

    List<InfrastructureAvailabilityDTO> getInfrastructureAvailabilityForEvent(Long eventId);
}
