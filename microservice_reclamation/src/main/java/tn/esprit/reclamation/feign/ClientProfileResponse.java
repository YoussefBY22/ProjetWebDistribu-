package tn.esprit.reclamation.feign;

public record ClientProfileResponse(Long id, String fullName, String email, boolean active) {
}
