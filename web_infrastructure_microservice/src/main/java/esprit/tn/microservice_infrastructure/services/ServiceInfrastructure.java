package esprit.tn.microservice_infrastructure.services;

import esprit.tn.microservice_infrastructure.DTO.*;
import esprit.tn.microservice_infrastructure.client.salleClient;
import esprit.tn.microservice_infrastructure.entites.Image;
import esprit.tn.microservice_infrastructure.entites.Infrastructure;
import esprit.tn.microservice_infrastructure.repository.InfrastructureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

@Service // Indique à Spring que cette classe contient la logique métier
public class ServiceInfrastructure implements IServiceInfrastructure {

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    // --- 1. CRUD ---

    @Override
    public Infrastructure addInfrastructure(Infrastructure infrastructure) {
        return infrastructureRepository.save(infrastructure);
    }

    @Override
    public Infrastructure updateInfrastructure(Long id, Infrastructure newInfra) {
        // On vérifie si l'infrastructure existe avant de la mettre à jour
        if (infrastructureRepository.existsById(id)) {
            newInfra.setId(id); // On force l'ID pour être sûr de modifier la bonne ligne
            return infrastructureRepository.save(newInfra);
        } else {
            return null; // Tu pourrais aussi lever une exception ici (ex: EntityNotFoundException)
        }
    }

    @Override
    public void deleteInfrastructure(Long id) {
        infrastructureRepository.deleteById(id);
    }

    @Override
    public List<Infrastructure> getAllInfrastructures() {
        return infrastructureRepository.findAll();
    }

    @Override
    public Infrastructure getInfrastructureById(Long id) {
        // Retourne null si non trouvé, sinon retourne l'objet
        return infrastructureRepository.findById(id).orElse(null);
    }

    // --- 2. RECHERCHE (Search) ---

    @Override
    public List<Infrastructure> searchByName(String name) {
        // Appelle la méthode personnalisée du Repository
        // Elle cherchera n'importe quel nom contenant cette chaîne (ex: "Gym" -> "Grand Gymnase")
        return infrastructureRepository.findByNameContainingIgnoreCase(name);
    }

    // --- 3. FILTRES (Filters) ---

    @Override
    public List<Infrastructure> filterByCity(String city) {
        return infrastructureRepository.findByCity(city);
    }

    @Override
    public List<Infrastructure> filterByPostalCode(String postalCode) {
        return infrastructureRepository.findByPostalCode(postalCode);
    }

    private final String UPLOAD_DIR = "uploads/";

    public Infrastructure creerAvecImages(InfrastructureDto dto, List<MultipartFile> files) throws IOException {

        // 1. Création de l'objet Infrastructure à partir du DTO
        Infrastructure infra = new Infrastructure();
        infra.setName(dto.getName());
        infra.setAddress(dto.getAddress());
        infra.setPostalCode(dto.getPostalCode());
        infra.setCity(dto.getCity());
        infra.setDescription(dto.getDescription());


        // Initialiser la liste pour éviter les NullPointer
        infra.setImages(new ArrayList<>());


        // 3. Traitement des images
        if (files != null && !files.isEmpty()) {
            for (MultipartFile file : files) {
                // A. Sauvegarde physique
                String nomFichier = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path chemin = Paths.get(UPLOAD_DIR + nomFichier);
                if (!Files.exists(chemin.getParent())) {
                    Files.createDirectories(chemin.getParent());
                }
                Files.copy(file.getInputStream(), chemin, StandardCopyOption.REPLACE_EXISTING);

                // B. Création de l'entité Image
                Image img = new Image();
                img.setUrl("/uploads/" + nomFichier);
                img.setNomFichier(nomFichier);
                img.setInfrastructure(infra); // Lier l'image à l'infra

                // C. Ajouter à la liste de l'infra
                infra.getImages().add(img);
            }
        }

        // 4. Sauvegarde finale (Le CascadeType.ALL sur 'images' va sauvegarder les images automatiquement)
        return infrastructureRepository.save(infra);
    }
    public Infrastructure modifierAvecImages(Long id, InfrastructureDto dto, List<MultipartFile> newFiles) throws IOException {

        // 1. Récupérer l'infra existante
        Infrastructure existingInfra = infrastructureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Infrastructure non trouvée avec l'id : " + id));

        // 2. Mise à jour des champs simples
        existingInfra.setName(dto.getName());
        existingInfra.setDescription(dto.getDescription());
        existingInfra.setCity(dto.getCity());
        existingInfra.setAddress(dto.getAddress());
        existingInfra.setPostalCode(dto.getPostalCode());
        // existingInfra.setActive(dto.isActive()); // Si tu as ce champ

        // 3. Gestion des images existantes (SUPPRESSION)
        // Le DTO contient la liste des images que l'utilisateur veut GARDER.
        // On doit retirer de la base celles qui ne sont PAS dans cette liste.

        if (dto.getImages() != null) {
            // On récupère les IDs des images que le front nous a renvoyés (celles à garder)
            List<Long> idsToKeep = dto.getImages().stream()
                    .map(Image::getId)
                    .toList();

            // On supprime de la liste de l'entité les images dont l'ID n'est pas dans idsToKeep
            // Hibernate se chargera de supprimer la ligne en base grâce à orphanRemoval=true (si configuré) ou Cascade
            existingInfra.getImages().removeIf(img -> !idsToKeep.contains(img.getId()));
        } else {
            // Si la liste est null (cas rare mais possible), on vide tout ?
            // Ou on ne fait rien ? À toi de voir. Ici je vide tout par sécurité si le front envoie une liste vide.
            existingInfra.getImages().clear();
        }

        // 4. Gestion des nouvelles images (AJOUT)
        if (newFiles != null && !newFiles.isEmpty()) {
            for (MultipartFile file : newFiles) {
                // A. Sauvegarde physique (Copier-coller de ta logique de create)
                String nomFichier = System.currentTimeMillis() + "_" + file.getOriginalFilename();
                Path chemin = Paths.get("uploads/" + nomFichier); // Utilise ta constante UPLOAD_DIR

                if (!Files.exists(chemin.getParent())) {
                    Files.createDirectories(chemin.getParent());
                }
                Files.copy(file.getInputStream(), chemin, StandardCopyOption.REPLACE_EXISTING);

                // B. Création de l'entité Image
                Image img = new Image();
                img.setUrl("/uploads/" + nomFichier);
                img.setNomFichier(nomFichier);
                img.setInfrastructure(existingInfra); // Liaison important

                // C. Ajout à la liste existante
                existingInfra.getImages().add(img);
            }
        }

        // 5. Sauvegarde finale
        return infrastructureRepository.save(existingInfra);
    }
    @Autowired
    private salleClient salleClient;

    public InfrastructureWithSalles getInfraWithSalles(Long infraId) {
        Infrastructure infra = getInfrastructureById(infraId);

        List<SalleDto> salles = salleClient.getSallesByInfrastructure(infraId);

        InfrastructureWithSalles response = new InfrastructureWithSalles();
        response.setInfrastructure(infra);
        response.setSalles(salles);

        return response;
    }
    @Override
    public SalleDto affecterSalleAInfrastructure(Long infraId, SalleCreateDto salleDto) {

        if (salleDto == null || salleDto.getId() == null) {
            throw new IllegalArgumentException("L'affectation nécessite l'identifiant d'une salle existante");
        }

        Infrastructure infra = infrastructureRepository.findById(infraId)
                .orElseThrow(() -> new RuntimeException("Infrastructure non trouvée"));

        return salleClient.createSalleForInfrastructure(infra.getId(), salleDto);
    }
}