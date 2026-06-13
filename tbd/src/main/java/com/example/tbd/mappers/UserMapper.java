package com.example.tbd.mappers;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Component;

import com.example.tbd.RequestDTOS.User.UserCreationRequest;
import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.models.User;

@Mapper
@Component
public interface UserMapper {
    @Mapping(target="refreshToken", ignore=true)
    @Mapping(target="refreshTokenExpiry", ignore=true)
    User UserCreationRequestToUserEntity(UserCreationRequest newUserRequest);

    List<UserNameResponse> UserEntitiesToUserNameResponse(List<User> userList);

    @Mapping(target="email", ignore = true)
    @Mapping(target="refreshToken", ignore=true)
    @Mapping(target="refreshTokenExpiry", ignore=true)
    User UserUpdateRequestToUserEntity(UserUpdateRequest updUserRequest);
    
}
