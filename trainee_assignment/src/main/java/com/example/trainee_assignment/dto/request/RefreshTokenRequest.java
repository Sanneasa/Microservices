package com.example.trainee_assignment.dto.request;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;


@Data
public class RefreshTokenRequest {

    @NotBlank(message = "refreshToken is required")
    @JsonProperty("refreshToken")
    private String refreshToken;
}
