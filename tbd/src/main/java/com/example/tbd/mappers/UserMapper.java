package com.example.tbd.mappers;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.tbd.RequestDTOS.User.UserCreationRequest;
import com.example.tbd.RequestDTOS.User.UserUpdateRequest;
import com.example.tbd.ResponseDTOS.User.UserNameResponse;
import com.example.tbd.ResponseDTOS.User.UserProfileResponse;
import com.example.tbd.models.User;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(target="refreshToken", ignore=true)
    @Mapping(target="refreshTokenExpiry", ignore=true)
    @Mapping(target="location", ignore=true)
    User UserCreationRequestToUserEntity(UserCreationRequest newUserRequest);

    List<UserNameResponse> UserEntitiesToUserNameResponse(List<User> userList);

    UserProfileResponse UserEntityToProfileResponse(User user);

    @Mapping(target="email", ignore = true)
    @Mapping(target="refreshToken", ignore=true)
    @Mapping(target="refreshTokenExpiry", ignore=true)
    @Mapping(target="location", ignore=true)
    @Mapping(target="googleSubjectIdentifier", ignore=true)
    User UserUpdateRequestToUserEntity(UserUpdateRequest updUserRequest);
    
}
