package com.example.tbd.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.tbd.services.AuthenticationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@Component
public class AuthSuccess implements AuthenticationSuccessHandler {
    private AuthenticationService authService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Autowired
    public AuthSuccess(AuthenticationService authService){
        this.authService = authService;
    }
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) throws IOException, ServletException {
        try{
        OidcUser user = (OidcUser)authentication.getPrincipal(); 
        String token = this.authService.oAuthUserCreation(user);
        response.setContentType("application/json");
        response.sendRedirect(this.frontendUrl + "/auth/callback?token="+token);
        response.getWriter().write(token);
    }
        catch(Exception e){
            e.printStackTrace();
            throw e;
        }

    
    }
}
