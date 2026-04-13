package tn.esprit.reclamation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.reclamation.domain.Reclamation;
import tn.esprit.reclamation.domain.ReclamationStatus;

import java.util.List;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {
    List<Reclamation> findByStatus(ReclamationStatus status);
    List<Reclamation> findBySalleId(Long salleId);
}
