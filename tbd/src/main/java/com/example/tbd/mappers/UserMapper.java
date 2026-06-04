package com.example.tbd.mappers;

import java.util.List;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.tbd.RequestDTOS.User.UserCreationRequest;
import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.models.User;

@Mapper
public interface UserMapper {
    User UserCreationRequestToUserEntity(UserCreationRequest newUserRequest);

    List<UserNameResponse> UserEntitiesToUserNameResponse(List<User> userList);

    @Mapping(target="email", ignore = true)
    User UserUpdateRequestToUserEntity(UserUpdateRequest updUserRequest);
    
}
