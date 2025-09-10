package com.example.trainee_assignment.dto.response;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FindUserResponse {

    private Integer id;

    private String userName;

    private String gender;

    private String phoneNumber;

    private boolean enabled;

    private List<String> roles;

}
