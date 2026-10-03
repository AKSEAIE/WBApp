package com.example.tbd.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.tbd.services.AuthenticationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@Component
public class AuthSuccess implements AuthenticationSuccessHandler {
    private AuthenticationService authService;
    private FrontendOrigins frontendOrigins;

    @Autowired
    public AuthSuccess(AuthenticationService authService, FrontendOrigins frontendOrigins){
        this.authService = authService;
        this.frontendOrigins = frontendOrigins;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
        Authentication authentication) throws IOException, ServletException {
        try{
            OidcUser user = (OidcUser)authentication.getPrincipal();
            String token = this.authService.oAuthUserCreation(user);
            response.sendRedirect(resolveTarget(request) + "/auth/callback?token=" + token);
        }
        catch(Exception e){
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Back to whichever frontend sent the user here, which is how two instances on different
     * ports can each hold their own signed-in user. FrontendOrigins vets the value, so an
     * origin that was never configured lands on the default rather than being trusted.
     */
    private String resolveTarget(HttpServletRequest request){
        HttpSession session = request.getSession(false);
        if(session == null){
            return this.frontendOrigins.fallback();
        }

        Object requested = session.getAttribute(FrontendOriginFilter.ORIGIN_SESSION_KEY);
        session.removeAttribute(FrontendOriginFilter.ORIGIN_SESSION_KEY);

        return this.frontendOrigins.resolve(requested == null ? null : requested.toString());
    }
}
