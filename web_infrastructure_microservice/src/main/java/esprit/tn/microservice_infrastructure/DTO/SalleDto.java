package esprit.tn.microservice_infrastructure.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalleDto {
    private Long id;
    private String name;
    private String description;
    private String location;
    private String category;
    private Double surface;
    private int capacity;
    private String price;
    private Set<Long> equipementIds;
    private Long infrastructureId;
}