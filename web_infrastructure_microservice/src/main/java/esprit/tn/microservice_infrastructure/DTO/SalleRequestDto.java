package esprit.tn.microservice_infrastructure.DTO;

import lombok.Data;

@Data
public class SalleRequestDto {
    private String name;
    private String description;
    private String location;
    private String category;
    private Double surface;
    private int capacity;
    private String price;
}