package com.example.course_management.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseUpdateStatusRequest {

    @NotNull(message ="IsEnabled most be not null")
     private boolean  enabled;

}
