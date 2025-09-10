package com.example.trainee_assignment.dto.response;
import lombok.Builder;
import lombok.Data;


@Builder
@Data
public class RegisterResponse {

    private String message;

    private String userName;


}
