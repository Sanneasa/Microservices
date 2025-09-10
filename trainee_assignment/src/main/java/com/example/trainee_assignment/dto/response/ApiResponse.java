package com.example.trainee_assignment.dto.response;
import lombok.Data;

import java.time.LocalDateTime;


@Data
public class ApiResponse<T> {

    private String message ;

    private int code;

    private LocalDateTime timestamp = LocalDateTime.now();

    private T payload;
}
