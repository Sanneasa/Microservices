package com.example.trainee_assignment.dto.request;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;


@Data
//@AllArgsConstructor
//@NoArgsConstructor
@RequiredArgsConstructor
public class UserEventMessage {

    private Integer id;

    private String eventType;

    @Column(unique = true, nullable = false)
    private String userName;

    @Column(length = 100, nullable = false)
    private String password;

    @Column(length = 10, nullable = false)
    private String gender;

    @Column(length = 20, nullable = false)
    private String phoneNumber;
}
