package esprit.tn.microservice_infrastructure.repository;

import esprit.tn.microservice_infrastructure.entites.Infrastructure; // Vérifie que ton Entité est bien dans ce package "entity"
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InfrastructureRepository extends JpaRepository<Infrastructure, Long> {

    // --- Méthodes de recherche personnalisées (optionnelles mais utiles) ---

    // Recherche par ville (basé sur l'attribut 'city' de ton entité)
    List<Infrastructure> findByCity(String city);


    // Recherche par code postal
    List<Infrastructure> findByPostalCode(String postalCode);

    // Recherche par nom qui contient un mot clé (insensible à la casse)
    // Exemple : recherche "gym" trouve "Gymnase A", "Grand Gymnase", etc.
    List<Infrastructure> findByNameContainingIgnoreCase(String name);
}