package com.example.course_management.dto.request;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@Data
@RequiredArgsConstructor
public class CourseMessageEvent {

    private String  eventType;
    private  Integer id;
    private  String title;
    private  String description;
    private BigDecimal price;

}
