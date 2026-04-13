package esprit.tn.microservice_infrastructure.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalleCreateDto {
    private Long id;
    private String name;
    private String description;
    private String location;
    private Category category;
    private Double surface;
    private int capacity;
    private String price;
}