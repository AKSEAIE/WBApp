package com.example.tbd.security;

import java.util.Arrays;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;


@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    
    private JwtAuthFilter jwtAuthFilter;
    private AuthSuccess authSuccess;

    @Autowired
    public SecurityConfiguration(JwtAuthFilter jwtAuthFilter, AuthSuccess authSuccess){
        this.jwtAuthFilter = jwtAuthFilter;
        this.authSuccess = authSuccess;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
        http.
        authorizeHttpRequests((auth)->auth.
        requestMatchers("/error").permitAll().
        requestMatchers(HttpMethod.GET,
            "/listing/name",
            "/listing/category",
            "/listing/price",
            "/listing/detailedListing/*",
            "/reviews/*",
            "/user/search/name/*"
        ).permitAll().
        anyRequest().
        authenticated()).
        sessionManagement((session)-> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).
        oauth2Login((oauth)->oauth.
        successHandler(this.authSuccess)).exceptionHandling((except)->except.
        authenticationEntryPoint((request, response, exception)->response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Authentication required")).
        accessDeniedHandler((request, response, exception)->response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied"))).
        addFilterBefore(this.jwtAuthFilter, UsernamePasswordAuthenticationFilter.class).
        cors((cors)->cors.configurationSource(corsScience())).csrf((csrf)->csrf.disable());
    
        return http.build();
}

    @Bean
    // @Order(Ordered.HIGHEST_PRECEDENCE)
    public UrlBasedCorsConfigurationSource corsScience(){
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(Arrays.asList("http://localhost:5173"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PATCH", "DELETE", "PUT"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
