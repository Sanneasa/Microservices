package com.example.trainee_assignment.dto.response;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;


@Builder
@Data
public class ResetPasswordResponse {

    private String message;
    private LocalDateTime timestamp;

}
