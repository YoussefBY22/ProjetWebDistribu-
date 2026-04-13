package tn.esprit.reservation.dto;

import tn.esprit.reservation.domain.Reservation;
import java.time.Instant;

public record ReservationResponse(
        Long id,
        Long eventId,
        String eventName,
        Long userId,
        String firstName,
        String lastName,
        String email,
        String status,
        Instant joinedAt
) {
    public static ReservationResponse fromEntity(Reservation r) {
        return new ReservationResponse(
                r.getId(), r.getEventId(), r.getEventName(), r.getUserId(),
                r.getFirstName(), r.getLastName(), r.getEmail(),
                r.getStatus().name(), r.getJoinedAt()
        );
    }
}
