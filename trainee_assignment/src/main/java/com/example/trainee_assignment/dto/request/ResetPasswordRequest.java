package com.example.trainee_assignment.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@AllArgsConstructor
public class ResetPasswordRequest {

    @NotBlank
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain: 8+ chars, 1 uppercase, 1 lowercase, 1 digit, 1 special character (@$!%*?&)")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String oldPassword;

    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String newPassword;


}
