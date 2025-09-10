package com.example.course_management.consumers;
import com.example.course_management.dto.response.UserEventMessage;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;


@Slf4j
@RequiredArgsConstructor
@Data
@Component
public class UserEventConsumer{


    @RabbitListener(queues = "user.events.queue")
    public void handleUserEvent(UserEventMessage message) {

        try {

            System.out.println("Received user event: " + message.getEventType() +
                    " for user: " + message.getId());

            switch (message.getEventType()) {
                case "USER_CREATED":
                    handleUserCreated(message);
                    break;
                case "USER_UPDATED":
                    handleUserUpdated(message);
                    break;
                case "USER_DELETED":
                    handleUserDeleted(message);
                    break;
            }

        }catch (Exception e) {
            // Log error and let RabbitMQ handle retry
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage()); // This will trigger retry mechanism
        }
    }

    private void handleUserCreated(UserEventMessage message) {
        // Create user profile in course service
        // Maybe initialize default course preferences
        System.out.println("Creating course profile for user: " + message.getId());
    }

    private void handleUserUpdated(UserEventMessage message) {
        // Update user data in course service
        System.out.println("Updating course profile for user: " + message.getId());
    }

    private void handleUserDeleted(UserEventMessage message) {
        // Clean up user-related course data
        System.out.println("Cleaning up courses for deleted user: " + message.getId());
    }

}