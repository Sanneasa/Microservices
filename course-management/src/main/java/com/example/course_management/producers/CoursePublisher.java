package com.example.course_management.producers;
import com.example.course_management.configs.RabbitMQConfig;
import com.example.course_management.dto.request.CourseMessageEvent;
import com.example.course_management.entRepo.CourseEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CoursePublisher {

    private final RabbitTemplate rabbitTemplate;

    public void coursePublisher(String eventType , CourseEntity course) {

        CourseMessageEvent courseMessage = new CourseMessageEvent();
        courseMessage.setEventType(eventType);
        courseMessage.setId(course.getId());
        courseMessage.setPrice(course.getPrice());
        courseMessage.setTitle(course.getTitle());
        courseMessage.setDescription(course.getDescription());

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.COURSE_EXCHANGE,
                RabbitMQConfig.COURSE_ROUTING,
                courseMessage
        );

        System.out.println("Published event: " + eventType + " for user: " + courseMessage.getId());

    }

}
