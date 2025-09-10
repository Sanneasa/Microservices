package com.example.course_management.consumers;


import com.example.course_management.dto.request.CourseMessageEvent;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Data
@Component
@Slf4j
public class CourseEventConsumer {

    @RabbitListener( queues = "course.event.queue")
    public void handleEventListener(CourseMessageEvent courseMessage) {

        try {

            System.out.println(
                    "Received from users :" + courseMessage.getId() + "Event Type :" +courseMessage.getEventType()
            );

            switch(courseMessage.getEventType()) {
                case "COURSE_CREATED":
                     handleCreateCourse(courseMessage);
                     break;
                case "COURSE_UPDATED" :
                     handleUpdateCourse(courseMessage);
                     break;
                case "COURSE_DELETED" :
                    handleDeleteCourse(courseMessage);
                    break;
            }

        }catch (Exception e) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,e.getMessage());

        }
    }

    public void handleCreateCourse(CourseMessageEvent message){

        System.out.println("Creating course profile for user: " + message.getId());

    }

    public void handleUpdateCourse(CourseMessageEvent message) {
        System.out.println("Update course profile for user: " + message.getId());
    }

    public void handleDeleteCourse(CourseMessageEvent message) {
        System.out.println("Update course profile for user: " + message.getId());
    }

}
