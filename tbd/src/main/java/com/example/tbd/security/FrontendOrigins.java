package com.example.tbd.security;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * The origins the SPA is allowed to be served from. One list feeds both CORS and the
 * post-login redirect, so standing up a second frontend instance on another port is a
 * matter of adding one entry rather than changing code in three places.
 */
@Component
public class FrontendOrigins {

    private final List<String> allowed;

    public FrontendOrigins(@Value("${app.frontend.allowed-origins}") String configured){
        this.allowed = Arrays.stream(configured.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .map(FrontendOrigins::normalise)
                .distinct()
                .toList();

        if(this.allowed.isEmpty()){
            throw new IllegalStateException("app.frontend.allowed-origins must name at least one origin");
        }
    }

    public List<String> all(){
        return this.allowed;
    }

    /** Where a login goes when it never said where it came from. */
    public String fallback(){
        return this.allowed.get(0);
    }

    /**
     * The origin to hand a freshly signed-in user back to. Anything not on the list falls
     * back rather than being honoured: the callback carries a JWT, so trusting this value
     * unchecked would hand a working token to whichever host asked for it.
     */
    public String resolve(String requested){
        if(requested == null || requested.isBlank()){
            return fallback();
        }
        String candidate = normalise(requested.trim());
        return this.allowed.contains(candidate) ? candidate : fallback();
    }

    private static String normalise(String origin){
        return origin.endsWith("/") ? origin.substring(0, origin.length() - 1) : origin;
    }
}
