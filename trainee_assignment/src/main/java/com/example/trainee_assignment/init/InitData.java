package com.example.trainee_assignment.init;

import com.example.trainee_assignment.entRepo.RoleEntity;
import com.example.trainee_assignment.entRepo.RoleRepository;
import com.example.trainee_assignment.entRepo.UserEntity;
import com.example.trainee_assignment.entRepo.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InitData {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    @PostConstruct
    void init() {

        // CREATE ROLE

        RoleEntity user = new RoleEntity();
        user.setName("USER");

        RoleEntity admin = new RoleEntity();
        admin.setName("ADMIN");

        roleRepository.saveAll(List.of(user,admin));
        // CREATE USER

        UserEntity user1 = new UserEntity();
        user1.setUserName("Nara");
        user1.setPassword(passwordEncoder.encode("nara@#123"));
        user1.setPhoneNumber("09788934");
        user1.setGender("Male");
        user1.setRoleEntityList(List.of(user));

//        UserEntity user2 = new UserEntity();
//        user2.setUserName("Neasa");
//        user2.setPassword(passwordEncoder.encode("neasa@#124"));
//        user2.setPhoneNumber("097890234");
//        user2.setGender("Male");
//        user2.setRoleEntityList(List.of(user,admin));

        UserEntity user3 = new UserEntity();
        user3.setUserName("Nana");
        user3.setPassword(passwordEncoder.encode("nana124"));
        user3.setPhoneNumber("0978990334");
        user3.setGender("Female");
        user3.setRoleEntityList(List.of(user));

        UserEntity user4 = new UserEntity();
        user4.setUserName("Sithong");
        user4.setPassword(passwordEncoder.encode("Sithong@#123"));
        user4.setPhoneNumber("0978990334");
        user4.setGender("Male");
        user4.setRoleEntityList(List.of(user));

        userRepository.saveAll(List.of(user1,user3,user4));


    }
}
