package tn.esprit.reclamation.messaging;

import java.time.Instant;

public record ReclamationResolvedEvent(
        Long reclamationId,
        Long clientId,
        String clientEmail,
        String title,
        Instant resolvedAt
) {
}
