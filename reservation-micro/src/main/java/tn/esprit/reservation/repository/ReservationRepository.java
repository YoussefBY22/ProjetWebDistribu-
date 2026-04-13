package tn.esprit.reservation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.reservation.domain.Reservation;

import java.time.Instant;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByUserId(Long userId);
    List<Reservation> findByEventId(Long eventId);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    // Recherche par plage de dates
    List<Reservation> findByJoinedAtBetween(Instant from, Instant to);

    // Stats : nombre de réservations par événement, trié desc
    @Query("SELECT r.eventId, r.eventName, COUNT(r) as total FROM Reservation r GROUP BY r.eventId, r.eventName ORDER BY total DESC")
    List<Object[]> countByEvent();
}
