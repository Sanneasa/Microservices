package com.example.trainee_assignment.dto.request;


import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserEventData {

    private Integer id;
    private String userName;
    private String gender;
    private String phoneNumber;
    private boolean enabled;
    private List<String> roles;

    }
