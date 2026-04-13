package esprit.tn.microservice_infrastructure.messaging;

import esprit.tn.microservice_infrastructure.DTO.SalleCreatedEvent;
import esprit.tn.microservice_infrastructure.config.RabbitMQConfig;
import esprit.tn.microservice_infrastructure.entites.Infrastructure;
import esprit.tn.microservice_infrastructure.repository.InfrastructureRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class SalleEventConsumer {

    @Autowired
    private InfrastructureRepository infrastructureRepository;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void handleSalleCreated(SalleCreatedEvent event) {
        Infrastructure infra = infrastructureRepository.findById(event.getInfrastructureId())
                .orElseThrow(() -> new RuntimeException("Infrastructure non trouvée"));

        if (infra.getNombreSalles() == null) {
            infra.setNombreSalles(1);
        } else {
            infra.setNombreSalles(infra.getNombreSalles() + 1);
        }

        infrastructureRepository.save(infra);

        System.out.println("Event reçu : salle créée = " + event.getSalleName());
    }
}