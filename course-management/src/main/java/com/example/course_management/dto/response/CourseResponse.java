package com.example.course_management.dto.response;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Builder
public class CourseResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer  id;

    private String title;

    private String  description;

    private BigDecimal price;

    private Timestamp createdAt;

    private Timestamp endTime;

    private boolean isEnabled;

}
