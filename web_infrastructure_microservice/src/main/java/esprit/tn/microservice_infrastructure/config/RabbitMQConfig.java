package esprit.tn.microservice_infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;


@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "salle.exchange";
    public static final String QUEUE = "infra.salle.queue";
    public static final String ROUTING_KEY = "salle.created";

    @Bean
    public TopicExchange salleExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue infraSalleQueue() {
        return new Queue(QUEUE);
    }

    @Bean
    public Binding salleBinding(Queue infraSalleQueue, TopicExchange salleExchange) {
        return BindingBuilder.bind(infraSalleQueue)
                .to(salleExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}