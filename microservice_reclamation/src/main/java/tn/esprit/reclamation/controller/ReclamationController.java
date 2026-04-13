package tn.esprit.reclamation.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.reclamation.domain.ReclamationStatus;
import tn.esprit.reclamation.dto.ReclamationRequest;
import tn.esprit.reclamation.dto.ReclamationResponse;
import tn.esprit.reclamation.service.ReclamationService;

import java.util.List;

@RestController
@RequestMapping("/api/reclamations")
public class ReclamationController {

    private final ReclamationService reclamationService;

    public ReclamationController(ReclamationService reclamationService) {
        this.reclamationService = reclamationService;
    }

    @PostMapping
    public ReclamationResponse create(@Valid @RequestBody ReclamationRequest request) {
        return ReclamationResponse.fromEntity(reclamationService.create(request));
    }

    @GetMapping
    public List<ReclamationResponse> findAll() {
        return reclamationService.findAll().stream().map(ReclamationResponse::fromEntity).toList();
    }

    @GetMapping("/{id}")
    public ReclamationResponse findById(@PathVariable Long id) {
        return ReclamationResponse.fromEntity(reclamationService.findById(id));
    }

    @PutMapping("/{id}")
    public ReclamationResponse update(@PathVariable Long id, @Valid @RequestBody ReclamationRequest request) {
        return ReclamationResponse.fromEntity(reclamationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        reclamationService.delete(id);
    }

    @PatchMapping("/{id}/assign")
    public ReclamationResponse assignAgent(@PathVariable Long id, @RequestParam String agent) {
        return ReclamationResponse.fromEntity(reclamationService.assignAgent(id, agent));
    }

    @PatchMapping("/{id}/status")
    public ReclamationResponse changeStatus(@PathVariable Long id, @RequestParam ReclamationStatus status) {
        return ReclamationResponse.fromEntity(reclamationService.changeStatus(id, status));
    }

    @PatchMapping("/{id}/escalate")
    public ReclamationResponse escalate(@PathVariable Long id) {
        return ReclamationResponse.fromEntity(reclamationService.escalatePriority(id));
    }

    // ========== SALLE-RELATED ENDPOINTS ==========
    
    /**
     * Get all reclamations for a specific salle
     */
    @GetMapping("/salle/{salleId}")
    public List<ReclamationResponse> findBySalleId(@PathVariable Long salleId) {
        return reclamationService.findBySalleId(salleId).stream()
                .map(ReclamationResponse::fromEntity)
                .toList();
    }

    /**
     * Create a reclamation for a specific salle
     */
    @PostMapping("/salle/{salleId}")
    public ReclamationResponse createForSalle(@PathVariable Long salleId, @Valid @RequestBody ReclamationRequest request) {
        return ReclamationResponse.fromEntity(reclamationService.createForSalle(salleId, request));
    }
}
