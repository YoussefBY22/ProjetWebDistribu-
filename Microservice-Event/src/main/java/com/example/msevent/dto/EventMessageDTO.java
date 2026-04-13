package com.example.msevent.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * EventMessageDTO - DTO pour la communication asynchrone via RabbitMQ
 *
 * Ce DTO représente un message d'événement qui sera envoyé via RabbitMQ
 * du microservice Event vers le microservice EquipementMicroservice.
 *
 * Il contient les informations minimales nécessaires pour que le microservice
 * Equipement puisse traiter l'utilisation des équipements lors de :
 * - création d'un événement (réservation des équipements)
 * - modification d'un événement (mise à jour de la réservation)
 * - suppression d'un événement (libération des équipements)
 */
public class EventMessageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long eventId;
    private String eventName;
    private String actionType;
    private String eventDescription;
    private Integer maxParticipants;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String location;
    private String status;
    private Long timestamp = System.currentTimeMillis();
    private String details;

    public EventMessageDTO() {}

    public EventMessageDTO(Long eventId, String eventName, String actionType, String eventDescription, Integer maxParticipants, LocalDateTime startDate, LocalDateTime endDate, String location, String status, Long timestamp, String details) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.actionType = actionType;
        this.eventDescription = eventDescription;
        this.maxParticipants = maxParticipants;
        this.startDate = startDate;
        this.endDate = endDate;
        this.location = location;
        this.status = status;
        this.timestamp = timestamp;
        this.details = details;
    }

    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getEventDescription() { return eventDescription; }
    public void setEventDescription(String eventDescription) { this.eventDescription = eventDescription; }
    public Integer getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(Integer maxParticipants) { this.maxParticipants = maxParticipants; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime startDate) { this.startDate = startDate; }
    public LocalDateTime getEndDate() { return endDate; }
    public void setEndDate(LocalDateTime endDate) { this.endDate = endDate; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Long getTimestamp() { return timestamp; }
    public void setTimestamp(Long timestamp) { this.timestamp = timestamp; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}
