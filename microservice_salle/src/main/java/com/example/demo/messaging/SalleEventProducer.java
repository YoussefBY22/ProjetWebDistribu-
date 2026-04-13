package com.example.demo.messaging;

import com.example.demo.config.RabbitMQConfig;
import com.example.demo.entities.SalleCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import com.example.demo.config.RabbitMQConfig;
import com.example.demo.entities.SalleCreatedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class SalleEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public SalleEventProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishSalleCreated(SalleCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                event
        );
    }
}