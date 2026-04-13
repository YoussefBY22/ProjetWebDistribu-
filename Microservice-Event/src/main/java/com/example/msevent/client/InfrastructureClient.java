package com.example.msevent.client;

import com.example.msevent.dto.InfrastructureDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@FeignClient(name = "microservice-infrastructure")
public interface InfrastructureClient {

    @GetMapping("/api/infrastructures")
    List<InfrastructureDTO> getAllInfrastructures();

    @GetMapping("/api/infrastructures/{id}")
    InfrastructureDTO getInfrastructureById(@PathVariable("id") Long id);
}
