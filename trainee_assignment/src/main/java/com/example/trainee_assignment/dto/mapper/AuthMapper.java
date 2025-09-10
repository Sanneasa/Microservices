package com.example.trainee_assignment.dto.mapper;

import com.example.trainee_assignment.dto.request.RegisterRequest;
import com.example.trainee_assignment.dto.response.FindUserResponse;
import com.example.trainee_assignment.entRepo.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {

    UserEntity fromRegisterRequest(RegisterRequest registerRequest);


    @Mapping(target = "roles", expression = "java(userEntity.getRoleEntityList().stream().map(com.example.trainee_assignment.entRepo.RoleEntity::getName).collect(java.util.stream.Collectors.toList()))")
//    @Mapping(target = "password", ignore = true)
    FindUserResponse  toUserEntityFindUserResponse(UserEntity userEntity);



}