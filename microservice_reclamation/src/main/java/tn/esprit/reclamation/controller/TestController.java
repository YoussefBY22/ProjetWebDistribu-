package tn.esprit.reclamation.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.reclamation.dto.ReclamationResponse;
import tn.esprit.reclamation.service.ReclamationService;

import java.util.List;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private final ReclamationService reclamationService;

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Reclamation Service is running!");
    }

    @GetMapping("/salle-reclamations/{salleId}")
    public ResponseEntity<List<ReclamationResponse>> getReclamationsBySalle(@PathVariable Long salleId) {
        try {
            List<ReclamationResponse> reclamations = reclamationService.findBySalleId(salleId)
                    .stream()
                    .map(ReclamationResponse::fromEntity)
                    .toList();
            return ResponseEntity.ok(reclamations);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}