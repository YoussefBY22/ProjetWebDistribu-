package tn.esprit.reclamation.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "notification-service", path = "/api/clients")
public interface NotificationServiceClient {

    @GetMapping("/{id}")
    ClientProfileResponse getClientById(@PathVariable("id") Long id);
}
