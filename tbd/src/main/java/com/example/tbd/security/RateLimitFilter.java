package com.example.tbd.security;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * A token bucket per caller, held in memory.
 *
 * In memory because the app runs as a single instance; the moment it runs as two this stops being
 * a shared limit and each instance enforces its own, which is the point to move it to Redis.
 *
 * Signed-in callers are keyed by user id and anonymous ones by address, so one user behind a shared
 * NAT does not spend everyone else's budget, and an anonymous scraper cannot buy more quota by
 * opening more connections. Writes get a tighter bucket than reads because they cost more and no
 * legitimate client needs to burst them.
 */
@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    @Value("${app.ratelimit.reads-per-minute:120}")
    private int readsPerMinute;

    @Value("${app.ratelimit.writes-per-minute:20}")
    private int writesPerMinute;

    /**
     * Off by default on purpose: a client can set X-Forwarded-For itself, so trusting it without a
     * proxy in front hands every caller an unlimited supply of fresh identities. Turn it on only
     * once something upstream is overwriting the header.
     */
    @Value("${app.ratelimit.trust-forwarded-for:false}")
    private boolean trustForwardedFor;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        boolean write = !("GET".equals(request.getMethod()) || "HEAD".equals(request.getMethod())
                || "OPTIONS".equals(request.getMethod()));
        int limit = write ? this.writesPerMinute : this.readsPerMinute;

        String key = (write ? "w|" : "r|") + callerKey(request);
        Bucket bucket = this.buckets.computeIfAbsent(key, k -> new Bucket(limit));

        if(!bucket.tryConsume(limit)){
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", "60");
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":429,\"title\":\"Too Many Requests\","
                    + "\"detail\":\"Slow down and try again in a minute\"}");
            return;
        }

        sweepIfCrowded();
        chain.doFilter(request, response);
    }

    /** Health checks are what tells you the box is alive; rate limiting them is self-defeating. */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request){
        return request.getRequestURI().startsWith("/actuator/health");
    }

    private String callerKey(HttpServletRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication != null && authentication.getPrincipal() instanceof Long userId){
            return "u:" + userId;
        }
        return "ip:" + clientAddress(request);
    }

    private String clientAddress(HttpServletRequest request){
        if(this.trustForwardedFor){
            String forwarded = request.getHeader("X-Forwarded-For");
            if(forwarded != null && !forwarded.isBlank()){
                return forwarded.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    /**
     * Without this the map grows one entry per address seen, forever, which turns the defence into
     * the memory leak it was meant to prevent.
     */
    private void sweepIfCrowded(){
        if(this.buckets.size() <= 10_000){
            return;
        }
        long cutoff = System.nanoTime() - 300_000_000_000L; // five minutes idle
        this.buckets.entrySet().removeIf(entry -> entry.getValue().idleSince() < cutoff);
    }

    private static final class Bucket {
        private static final long WINDOW_NANOS = 60_000_000_000L;

        private double tokens;
        private long lastRefill = System.nanoTime();

        private Bucket(int limit){
            this.tokens = limit;
        }

        synchronized boolean tryConsume(int limit){
            long now = System.nanoTime();
            double refill = (now - this.lastRefill) / (double) WINDOW_NANOS * limit;
            this.tokens = Math.min(limit, this.tokens + refill);
            this.lastRefill = now;

            if(this.tokens < 1){
                return false;
            }
            this.tokens -= 1;
            return true;
        }

        synchronized long idleSince(){
            return this.lastRefill;
        }
    }
}
