package com.example.trainee_assignment.configs.security;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class   RabbitMQConfig {


    // Constants queues configuration
    public static final String EXCHANGE_NAME = "user.events.exchange";
    public static final String QUEUE_NAME = "user.events.queue";
    public static final String ROUTING_KEY = "user.events";
//    public static final String DLQ_NAME = "user.events.dlq";

    //================== INFRASTRUCTURE COMPONENT=========================


    // Main Topic  exchange for user events
    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    // dead Letter  Queue for field message
    @Bean
    public Queue queue() {
        return QueueBuilder.durable(QUEUE_NAME)
                .withArgument("x-message-ttl", 300000)  // 5 minutes TTL - matches existing queue
                .withArgument("x-dead-letter-exchange", "") // Empty string = default exchange
//                .withArgument("x-dead-letter-routing-key", "user.events.dlq") // DLQ routing
                .build();
    }

     // Binding between exchange and queue
    @Bean
    public Binding binding() {
        return BindingBuilder
                .bind(queue())
                .to(exchange())
                .with(ROUTING_KEY);
    }


 // ============= CONNECTION AND TEMPLATE CONFIGURATION =============
    @Bean
    public ConnectionFactory connectionFactory() {
        CachingConnectionFactory factory = new CachingConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");
        factory.setVirtualHost("/");
        factory.setPublisherConfirmType(CachingConnectionFactory.ConfirmType.CORRELATED);
        factory.setPublisherReturns(true);

        // Connection pool setting for better performance
        factory.setChannelCacheSize(10);
//        factory.setConnectionCacheSize(3);
        factory.setConnectionTimeout(30000); // 30 second
        return factory;
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(new Jackson2JsonMessageConverter() );
        template.setMandatory(true);

        // Publisher confirm callback
        template.setConfirmCallback((correlationData, ack, cause) -> {
            if (ack) {
                System.out.println("Message sent successfully");
            } else {
                System.out.println("Message failed to send: " + cause);
            }
        });

        // Return callback for unroutable message
        template.setReturnsCallback(returned -> {
            System.out.println("Message returned: " + returned.getMessage());
        });
        return template;
    }
}