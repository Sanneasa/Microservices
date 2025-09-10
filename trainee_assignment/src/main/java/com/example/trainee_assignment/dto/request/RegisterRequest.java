package com.example.trainee_assignment.dto.request;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @Column(unique = true, nullable = false,length = 100)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 100, message = "Username must be between 3 and 100 characters")
    private String userName;

    @NotBlank
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must contain: 8+ chars, 1 uppercase, 1 lowercase, 1 digit, 1 special character (@$!%*?&)")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;

    @NotBlank(message = "ConfirmedPassword is required")
    @Size(min = 8, max = 100, message = "Confirmed password must be between 8 and 100 characters")
    private String confirmedPassword;

    @NotBlank(message = "Gender is required")
    private String gender;

    @NotBlank(message = "PhoneNumber is required")
    private String phoneNumber;


}
