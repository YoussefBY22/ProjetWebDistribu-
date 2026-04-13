package com.example.msevent.dto;

/**
 * DTO (Data Transfer Object) pour retourner les statistiques sur les événements
 * Un DTO est un objet simple qui sert à transférer des données entre la couche service et l'API
 */
public class EventStatisticsDTO {
    private Long totalEvents;
    private Long upcomingEvents;
    private Long ongoingEvents;
    private Long finishedEvents;
    private Long cancelledEvents;
    private Double averageParticipants;
    private Double averageRating;

    // ============= Constructeurs =============

    public EventStatisticsDTO() {
    }

    public EventStatisticsDTO(Long totalEvents, Long upcomingEvents, Long ongoingEvents,
                             Long finishedEvents, Long cancelledEvents, 
                             Double averageParticipants, Double averageRating) {
        this.totalEvents = totalEvents;
        this.upcomingEvents = upcomingEvents;
        this.ongoingEvents = ongoingEvents;
        this.finishedEvents = finishedEvents;
        this.cancelledEvents = cancelledEvents;
        this.averageParticipants = averageParticipants;
        this.averageRating = averageRating;
    }

    // ============= Getters et Setters =============

    public Long getTotalEvents() {
        return totalEvents;
    }

    public void setTotalEvents(Long totalEvents) {
        this.totalEvents = totalEvents;
    }

    public Long getUpcomingEvents() {
        return upcomingEvents;
    }

    public void setUpcomingEvents(Long upcomingEvents) {
        this.upcomingEvents = upcomingEvents;
    }

    public Long getOngoingEvents() {
        return ongoingEvents;
    }

    public void setOngoingEvents(Long ongoingEvents) {
        this.ongoingEvents = ongoingEvents;
    }

    public Long getFinishedEvents() {
        return finishedEvents;
    }

    public void setFinishedEvents(Long finishedEvents) {
        this.finishedEvents = finishedEvents;
    }

    public Long getCancelledEvents() {
        return cancelledEvents;
    }

    public void setCancelledEvents(Long cancelledEvents) {
        this.cancelledEvents = cancelledEvents;
    }

    public Double getAverageParticipants() {
        return averageParticipants;
    }

    public void setAverageParticipants(Double averageParticipants) {
        this.averageParticipants = averageParticipants;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    @Override
    public String toString() {
        return "EventStatisticsDTO{" +
                "totalEvents=" + totalEvents +
                ", upcomingEvents=" + upcomingEvents +
                ", ongoingEvents=" + ongoingEvents +
                ", finishedEvents=" + finishedEvents +
                ", cancelledEvents=" + cancelledEvents +
                ", averageParticipants=" + averageParticipants +
                ", averageRating=" + averageRating +
                '}';
    }
}
