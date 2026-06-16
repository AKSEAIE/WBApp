package com.example.tbd.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import com.example.tbd.RequestDTOS.User.UserCreationRequest;
import com.example.tbd.models.User;

@Service
public class AuthenticationService {
    private UserService userService;
    private JWTService jwtService;

    @Autowired
    public AuthenticationService(UserService userService, JWTService jwtService){
        this.userService = userService;
        this.jwtService = jwtService;
    }

    public String oAuthUserCreation(OidcUser user){
        UserCreationRequest dto = new UserCreationRequest(user.getGivenName(), user.getFamilyName(), user.getEmail(), user.getSubject());
        User newUser = this.userService.saveNewUserOrGetExistingUser(dto);  
        return this.jwtService.generateToken(newUser.getUserId());
    }

}
