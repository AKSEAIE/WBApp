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
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestRedirectFilter;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;


@Configuration
@EnableWebSecurity
public class SecurityConfiguration {
    
    private JwtAuthFilter jwtAuthFilter;
    private AuthSuccess authSuccess;
    private FrontendOriginFilter frontendOriginFilter;
    private FrontendOrigins frontendOrigins;
    private RateLimitFilter rateLimitFilter;

    @Autowired
    public SecurityConfiguration(JwtAuthFilter jwtAuthFilter, AuthSuccess authSuccess,
            FrontendOriginFilter frontendOriginFilter, FrontendOrigins frontendOrigins,
            RateLimitFilter rateLimitFilter){
        this.jwtAuthFilter = jwtAuthFilter;
        this.authSuccess = authSuccess;
        this.frontendOriginFilter = frontendOriginFilter;
        this.frontendOrigins = frontendOrigins;
        this.rateLimitFilter = rateLimitFilter;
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
        // After the JWT filter on purpose, so a signed-in caller is keyed by user id rather than
        // sharing one address-wide bucket with everyone else behind the same NAT.
        addFilterAfter(this.rateLimitFilter, JwtAuthFilter.class).
        addFilterBefore(this.frontendOriginFilter, OAuth2AuthorizationRequestRedirectFilter.class).
        cors((cors)->cors.configurationSource(corsScience())).csrf((csrf)->csrf.disable());
    
        return http.build();
}

    @Bean
    // @Order(Ordered.HIGHEST_PRECEDENCE)
    public UrlBasedCorsConfigurationSource corsScience(){
        CorsConfiguration config = new CorsConfiguration();
        // Same list the post-login redirect is vetted against, so a second frontend instance
        // needs one property entry rather than a change in two places that can drift apart.
        config.setAllowedOrigins(this.frontendOrigins.all());
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PATCH", "DELETE", "PUT"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
