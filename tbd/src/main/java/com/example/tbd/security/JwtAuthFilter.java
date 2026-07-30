package com.example.tbd.security;

import java.io.IOException;
import java.util.Enumeration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.tbd.services.JWTService;

import io.jsonwebtoken.lang.Collections;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{

    private JWTService jwtService; 

    @Autowired
    public JwtAuthFilter(JWTService jwtService){
        this.jwtService = jwtService;
    }


    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        System.out.println("Auth filter reached");
        String authHeader = request.getHeader("Authorization");
        System.out.println(authHeader);
        String token = null;
        Long userId = null;
        if(authHeader != null && authHeader.startsWith("Bearer ")){
            System.out.println("zero");
            token = authHeader.substring(7);
            System.out.println(token);
            System.out.println("from auth filter token: "+ this.jwtService.getIdFromToken(token));
            userId = Long.parseLong(this.jwtService.getIdFromToken(token));   
            System.out.println("from auth filter: "+ userId);
        }
        else{
            System.out.println("reached else statement");;
        }

        if(userId != null && SecurityContextHolder.getContext().getAuthentication() == null){
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
            System.out.println("first");
            SecurityContextHolder.getContext().setAuthentication(authToken);
            System.out.println("second");
        }
        System.out.println("reached do filter");
        // System.out.println(request.getReader().readLine());
        // System.out.println(response.getReaad());
        System.out.println("Authentication in context: " + 
    SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        filterChain.doFilter(request, response);
        System.out.println("the absolute point");
    }

}
