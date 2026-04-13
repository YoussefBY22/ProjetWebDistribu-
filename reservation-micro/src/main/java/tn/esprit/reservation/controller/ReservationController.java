package tn.esprit.reservation.controller;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.reservation.dto.EventStatDto;
import tn.esprit.reservation.dto.ReservationRequest;
import tn.esprit.reservation.dto.ReservationResponse;
import tn.esprit.reservation.service.ReservationService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping
    public ReservationResponse create(@Valid @RequestBody ReservationRequest req) {
        return ReservationResponse.fromEntity(service.create(req));
    }

    @GetMapping
    public List<ReservationResponse> findAll() {
        return service.findAll().stream().map(ReservationResponse::fromEntity).toList();
    }

    @GetMapping("/user/{userId}")
    public List<ReservationResponse> findByUser(@PathVariable Long userId) {
        return service.findByUser(userId).stream().map(ReservationResponse::fromEntity).toList();
    }

    @PatchMapping("/{id}/status")
    public ReservationResponse updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return ReservationResponse.fromEntity(service.updateStatus(id, body.get("status")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public List<ReservationResponse> searchByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.searchByDate(date).stream().map(ReservationResponse::fromEntity).toList();
    }

    @GetMapping("/stats/by-event")
    public List<EventStatDto> statsByEvent() {
        return service.getStatsByEvent();
    }
}
