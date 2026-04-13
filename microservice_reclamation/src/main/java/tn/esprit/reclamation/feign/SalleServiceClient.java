package tn.esprit.reclamation.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "salle-service", url = "http://localhost:8081")
public interface SalleServiceClient {
    
    @GetMapping("/api/salles/{id}")
    SalleDto getSalleById(@PathVariable("id") Long id);
}

class SalleDto {
    private Long id;
    private String name;
    private String description;
    private String location;
    private String category;
    private Double surface;
    private int capacity;
    private String price;
    
    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public Double getSurface() { return surface; }
    public void setSurface(Double surface) { this.surface = surface; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
}