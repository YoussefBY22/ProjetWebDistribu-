package com.example.demo.feign;

import com.example.demo.dto.ReclamationDto;
import com.example.demo.dto.ReclamationRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "reclamation-service", url = "http://localhost:8082")
public interface ReclamationServiceClient {

    @GetMapping("/api/reclamations/salle/{salleId}")
    List<ReclamationDto> getReclamationsBySalleId(@PathVariable("salleId") Long salleId);

    @PostMapping("/api/reclamations/salle/{salleId}")
    ReclamationDto createReclamationForSalle(@PathVariable("salleId") Long salleId, @RequestBody ReclamationRequestDto request);

    @PostMapping("/api/reclamations")
    ReclamationDto createReclamation(@RequestBody ReclamationRequestDto request);

    @GetMapping("/api/reclamations")
    List<ReclamationDto> getAllReclamations();
}
