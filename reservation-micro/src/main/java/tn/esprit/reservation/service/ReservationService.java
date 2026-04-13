package tn.esprit.reservation.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.reservation.domain.Reservation;
import tn.esprit.reservation.domain.ReservationStatus;
import tn.esprit.reservation.dto.EventStatDto;
import tn.esprit.reservation.dto.ReservationRequest;
import tn.esprit.reservation.repository.ReservationRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository repo;

    public ReservationService(ReservationRepository repo) {
        this.repo = repo;
    }

    public Reservation create(ReservationRequest req) {
        if (repo.existsByUserIdAndEventId(req.userId(), req.eventId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Vous avez déjà réservé cet événement.");
        }
        Reservation r = new Reservation();
        r.setEventId(req.eventId());
        r.setEventName(req.eventName());
        r.setUserId(req.userId());
        r.setFirstName(req.firstName());
        r.setLastName(req.lastName());
        r.setEmail(req.email());
        r.setStatus(ReservationStatus.EN_ATTENTE);
        return repo.save(r);
    }

    public List<Reservation> findAll() {
        return repo.findAll();
    }

    public List<Reservation> findByUser(Long userId) {
        return repo.findByUserId(userId);
    }

    public Reservation findById(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Réservation introuvable"));
    }

    public Reservation updateStatus(Long id, String status) {
        Reservation r = findById(id);
        try {
            r.setStatus(ReservationStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Statut invalide: " + status);
        }
        return repo.save(r);
    }

    public void delete(Long id) {
        findById(id);
        repo.deleteById(id);
    }

    public List<Reservation> searchByDate(LocalDate date) {
        Instant from = date.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = date.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();
        return repo.findByJoinedAtBetween(from, to);
    }

    public List<EventStatDto> getStatsByEvent() {
        return repo.countByEvent().stream()
                .map(row -> new EventStatDto(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue()
                ))
                .toList();
    }
}
