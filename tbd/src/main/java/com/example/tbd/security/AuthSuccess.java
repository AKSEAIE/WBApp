package com.example.tbd.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.example.tbd.services.AuthenticationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;



public class AuthSuccess implements AuthenticationSuccessHandler {
    private AuthenticationService authService;

    @Autowired
    public AuthSuccess(AuthenticationService authService){
        this.authService = authService;
    }
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) throws IOException, ServletException {
        OidcUser user = (OidcUser)authentication.getPrincipal(); 
        this.authService.oAuthUserCreation(user);

    }

}
