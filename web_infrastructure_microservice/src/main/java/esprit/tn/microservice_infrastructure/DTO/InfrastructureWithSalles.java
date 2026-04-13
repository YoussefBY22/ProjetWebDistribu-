package esprit.tn.microservice_infrastructure.DTO;

import esprit.tn.microservice_infrastructure.entites.Infrastructure;
import lombok.Data;

import java.util.List;

@Data
public class InfrastructureWithSalles {
    private Infrastructure infrastructure;
    private List<SalleDto> salles;
}