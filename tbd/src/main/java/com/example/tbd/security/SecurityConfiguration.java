package com.example.tbd.security;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.AnnotationConfigBeanDefinitionParser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

import com.example.tbd.services.AuthenticationService;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
        try (AnnotationConfigApplicationContext config = new AnnotationConfigApplicationContext()) {
            AuthSuccess successHandler = new AuthSuccess(config.getBean(AuthenticationService.class));
            http.authorizeHttpRequests((auth)->auth.anyRequest().authenticated()).oauth2Login((oauth)->oauth.successHandler(successHandler));
        }
        return http.build();
}
}
