package tn.esprit.reservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReservationRequest(
        @NotNull Long eventId,
        String eventName,
        @NotNull Long userId,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email
) {}
