package esprit.tn.microservice_infrastructure.DTO;

import esprit.tn.microservice_infrastructure.entites.Image;
import lombok.Data;

import java.util.List;

@Data
public class InfrastructureDto {
    private String name;
    private String address;
    private String postalCode;
    private String city;
    private String description;
    private List<Image> images;

    // Pas besoin d'ID ni de liste d'équipements pour la création simple
}
