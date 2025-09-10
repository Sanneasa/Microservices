package com.example.course_management.configs;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
@EnableRabbit
public class RabbitMQConfig {


    // CONSUMER FOR COURSE  IS PRI
    public static final String EXCHANGE_NAME = "user.events.exchange";
    public static final String QUEUE_NAME = "user.events.queue";
    public static final String ROUTING_KEY = "user.events";


    // Course is consumers and course is consumers
    public static final String COURSE_EXCHANGE = "course.event.exchange";
    public static final String COURSE_QUEUE = "course.event.queue";
    public static final String COURSE_ROUTING = "course.event.events";


    @Bean
    public TopicExchange change() {
        return new TopicExchange(COURSE_EXCHANGE);
    }

    @Bean
    public Queue queue(){
        return QueueBuilder
                .durable(COURSE_QUEUE)
                .withArgument("x-message-ttl", 300000)  // 5 minutes TTL - matches existing queue
                .withArgument("x-dead-letter-exchange", "")
                .build();
    }

    @Bean
    public Binding binding() {

        return BindingBuilder
                .bind(queue())
                .to(change())
                .with(COURSE_ROUTING);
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
        // Only channel cache in default mode
        factory.setChannelCacheSize(10);

        return factory;
    }

    // ============= LISTENER CONFIGURATION =============
    @Bean
    public RabbitListenerContainerFactory<SimpleMessageListenerContainer>
         rabbitListenerContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());

        // Consumer configuration
        factory.setConcurrentConsumers(1); // Start with 1 consumer
        factory.setMaxConcurrentConsumers(5); // Scale up to 5 consumers (reduced from 25)
        factory.setPrefetchCount(10); // Re-enabled prefetch

        // Error handling configuration
        factory.setDefaultRequeueRejected(false); // Don't requeue failed messages
        factory.setAcknowledgeMode(AcknowledgeMode.AUTO);

        // Retry configuration
        factory.setMissingQueuesFatal(false); // Don't fail if queue is missing initially

        return factory;
    }

    // RabbitMQ Configuration
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(messageConverter());
        // No need for publisher callbacks in consumer service
        return template;
    }

    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}