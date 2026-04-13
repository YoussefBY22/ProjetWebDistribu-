package esprit.tn.microservice_infrastructure.client;

import esprit.tn.microservice_infrastructure.DTO.SalleCreateDto;
import esprit.tn.microservice_infrastructure.DTO.SalleDto;
import esprit.tn.microservice_infrastructure.DTO.SalleRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "microservice-salle")
public interface salleClient {

    @GetMapping("/api/salle/byInfrastructure/{infraId}")
    List<SalleDto> getSallesByInfrastructure(@PathVariable Long infraId);

    @PostMapping("/api/salle/infrastructure/{infraId}")
    SalleDto createSalleForInfrastructure(@PathVariable Long infraId,
                                          @RequestBody SalleCreateDto dto);
}