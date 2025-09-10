package com.example.course_management.dto.request;


import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Builder
public class CourseRequest {


    @NotBlank(message = "Tittle is required and cannot be empty")
    private String title;

    @NotBlank(message = "Description is required and cannot be empty")
   @Size(max =500, message = "Description most be exceed 500 characters")
    private String  description;

    @NotNull(message = "Price is required")
    @DecimalMin(value ="0.0" ,inclusive = false,message ="Price most be greater than 0")
    @DecimalMax(value = "1000000.0",message = "Price most be not exceed 1000000.0")
    private BigDecimal price;

    @NotNull(message = "Created Date is required")
//    @PastOrPresent(message = "Create date must be in the past or present")
    private Timestamp createdAt;

    @NotNull( message = "End time is required")
    private Timestamp endTime;

    @NotNull(message = "Status must be not null")
    private boolean enabled;


    
}
