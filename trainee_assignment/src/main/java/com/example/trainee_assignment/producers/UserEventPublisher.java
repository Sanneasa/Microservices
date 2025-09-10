package com.example.trainee_assignment.producers;

import com.example.trainee_assignment.configs.security.RabbitMQConfig;
import com.example.trainee_assignment.dto.request.UserEventMessage;
import com.example.trainee_assignment.entRepo.UserEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishUserEvent(String eventType, UserEntity user) {

        UserEventMessage message = new UserEventMessage();
        message.setEventType(eventType);
        message.setId(user.getId());
        message.setUserName(user.getUserName());
        message.setPassword(user.getPassword());


        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE_NAME,
                RabbitMQConfig.ROUTING_KEY,
                message
        );
        System.out.println("Published event: " + eventType + " for user: " + user.getId());
    }


}
