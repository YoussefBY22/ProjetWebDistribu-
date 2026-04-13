package com.example.demo.repositories;

import com.example.demo.entities.Category;
import com.example.demo.entities.Salle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalleRepository extends JpaRepository<Salle,Long> {

    //communication with infra
    List<Salle> findByInfrastructureId(Long infraId);

    List<Salle> findByNameContainingIgnoreCase(String name);

    List<Salle> findByCategory(Category category);

    List<Salle> findByCapacityBetween(Integer minCapacity, Integer maxCapacity);

    List<Salle> findByLocationContainingIgnoreCase(String location);

    @Query("SELECT s FROM Salle s WHERE " +
            "(:name IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:category IS NULL OR s.category = :category) AND " +
            "(:minCapacity IS NULL OR s.capacity >= :minCapacity) AND " +
            "(:maxCapacity IS NULL OR s.capacity <= :maxCapacity) AND " +
            "(:location IS NULL OR LOWER(s.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    List<Salle> findSallesWithFilters(@Param("name") String name,
                                      @Param("category") Category category,
                                      @Param("minCapacity") Integer minCapacity,
                                      @Param("maxCapacity") Integer maxCapacity,
                                      @Param("location") String location);
}
