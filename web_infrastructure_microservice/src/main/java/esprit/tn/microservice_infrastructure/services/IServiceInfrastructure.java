package esprit.tn.microservice_infrastructure.services;

import esprit.tn.microservice_infrastructure.DTO.*;
import esprit.tn.microservice_infrastructure.entites.Infrastructure;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface IServiceInfrastructure {

    // --- CRUD ---
    Infrastructure addInfrastructure(Infrastructure infrastructure);

    Infrastructure updateInfrastructure(Long id, Infrastructure infrastructure);

    void deleteInfrastructure(Long id);

    List<Infrastructure> getAllInfrastructures();

    Infrastructure getInfrastructureById(Long id);

    // --- RECHERCHE (Search) ---
    // Recherche par mot-clé dans le nom (ex: "Gym" trouve "Gymnase")
    List<Infrastructure> searchByName(String name);

    // --- FILTRES (Filters) ---
    // Filtrer par ville
    List<Infrastructure> filterByCity(String city);

    // Filtrer par code postal
    List<Infrastructure> filterByPostalCode(String postalCode);
    public Infrastructure creerAvecImages(InfrastructureDto dto, List<MultipartFile> files) throws Exception;
    public Infrastructure modifierAvecImages(Long id, InfrastructureDto dto, List<MultipartFile> newFiles) throws IOException;

    //Communication with salle
    public InfrastructureWithSalles getInfraWithSalles(Long infraId) ;
    SalleDto affecterSalleAInfrastructure(Long infraId, SalleCreateDto salleDto);
}