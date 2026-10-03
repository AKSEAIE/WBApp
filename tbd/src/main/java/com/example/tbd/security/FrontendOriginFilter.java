package com.example.tbd.security;

import java.io.IOException;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Remembers which frontend started a login so AuthSuccess can send the token back to it.
 *
 * This has to happen on the authorization request, the last moment the browser is still on
 * the SPA's own origin. By the time Google redirects back, the only thing left tying the
 * request to its starting point is the session, so the origin rides along there.
 */
@Component
public class FrontendOriginFilter extends OncePerRequestFilter {

    static final String ORIGIN_SESSION_KEY = "frontendOrigin";

    private static final String AUTHORIZATION_PATH = "/oauth2/authorization/";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String origin = request.getParameter("origin");
        if(origin != null && !origin.isBlank()){
            // Stored as sent and vetted on the way out, so one allowlist governs the redirect.
            request.getSession(true).setAttribute(ORIGIN_SESSION_KEY, origin);
        }
        chain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        return !request.getRequestURI().startsWith(AUTHORIZATION_PATH);
    }
}
