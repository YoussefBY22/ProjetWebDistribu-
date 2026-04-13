package com.example.msevent.dto;

public class InfrastructureAvailabilityDTO {
    private InfrastructureDTO infrastructure;
    private boolean available;
    private Long assignedEventId;
    private String assignedEventName;
    private boolean assignedToCurrentEvent;

    public InfrastructureDTO getInfrastructure() {
        return infrastructure;
    }

    public void setInfrastructure(InfrastructureDTO infrastructure) {
        this.infrastructure = infrastructure;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public Long getAssignedEventId() {
        return assignedEventId;
    }

    public void setAssignedEventId(Long assignedEventId) {
        this.assignedEventId = assignedEventId;
    }

    public String getAssignedEventName() {
        return assignedEventName;
    }

    public void setAssignedEventName(String assignedEventName) {
        this.assignedEventName = assignedEventName;
    }

    public boolean isAssignedToCurrentEvent() {
        return assignedToCurrentEvent;
    }

    public void setAssignedToCurrentEvent(boolean assignedToCurrentEvent) {
        this.assignedToCurrentEvent = assignedToCurrentEvent;
    }
}
