package com.example.msevent.repositories;

import com.example.msevent.entites.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Interface EventRepository pour accéder à la base de données.
 * Elle hérite de JpaRepository qui fournit automatiquement les méthodes CRUD de base.
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * Recherche intelligente : trouve les événements qui correspondent au texte saisi
     * Cherche dans le name, la description et la location
     */
    @Query("SELECT e FROM Event e WHERE " +
            "LOWER(e.name) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "LOWER(e.description) LIKE LOWER(CONCAT('%', :searchText, '%')) OR " +
            "LOWER(e.location) LIKE LOWER(CONCAT('%', :searchText, '%'))")
    List<Event> searchByText(@Param("searchText") String searchText);

    /**
     * Récupère tous les événements à venir (qui n'ont pas encore commencé)
     */
    List<Event> findByStatus(String status);

    /**
     * Récupère les événements qui vont se dérouler après une certaine date
     */
    List<Event> findByStartDateAfter(LocalDateTime date);

    /**
     * Récupère les événements qui se déroulent avant une certaine date
     */
    List<Event> findByStartDateBefore(LocalDateTime date);

    /**
     * Récupère les événements dans une plage de dates
     */
    @Query("SELECT e FROM Event e WHERE e.startDate BETWEEN :startDate AND :endDate")
    List<Event> findEventsBetweenDates(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);

    /**
     * Compte le nombre d'événements avec un status donné
     */
    Long countByStatus(String status);

    Optional<Event> findFirstByInfrastructureIdAndIdNot(Long infrastructureId, Long id);

    @Query("SELECT COUNT(e) FROM Event e WHERE e.infrastructureId = :infraId " +
            "AND (:excludedEventId IS NULL OR e.id <> :excludedEventId) " +
            "AND e.startDate < :endDate AND e.endDate > :startDate")
    Long countInfrastructureConflicts(@Param("infraId") Long infraId,
                                      @Param("startDate") LocalDateTime startDate,
                                      @Param("endDate") LocalDateTime endDate,
                                      @Param("excludedEventId") Long excludedEventId);

    @Query("SELECT e FROM Event e WHERE e.infrastructureId = :infraId " +
            "AND (:excludedEventId IS NULL OR e.id <> :excludedEventId) " +
            "AND e.startDate < :endDate AND e.endDate > :startDate ORDER BY e.startDate ASC")
    List<Event> findInfrastructureConflicts(@Param("infraId") Long infraId,
                                            @Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate,
                                            @Param("excludedEventId") Long excludedEventId);
}
