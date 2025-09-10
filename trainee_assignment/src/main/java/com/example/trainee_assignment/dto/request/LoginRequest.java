package com.example.trainee_assignment.dto.request;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class  LoginRequest {

    @Column(unique = true, nullable = false,length = 100)
    private String userName;

    @Column(length = 100,nullable = false)
    private String password;


}
