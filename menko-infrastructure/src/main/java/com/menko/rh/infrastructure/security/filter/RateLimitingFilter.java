package com.menko.rh.infrastructure.security.filter;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final boolean trustProxy;

    // Auth endpoints: 5 req/min to prevent brute force
    private static final int AUTH_LIMIT = 5;
    private static final int GENERAL_LIMIT = 100;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    // Caffeine cache: max 50 000 IPs, eviction after 5 min idle to prevent memory exhaustion under attack
    private final Cache<String, Bucket> bucketCache = Caffeine.newBuilder()
            .maximumSize(50_000)
            .expireAfterAccess(5, TimeUnit.MINUTES)
            .build();

    public RateLimitingFilter(ObjectMapper objectMapper,
                               @Value("${app.security.trust-proxy:false}") boolean trustProxy) {
        this.objectMapper = objectMapper;
        this.trustProxy = trustProxy;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String clientIp = extractClientIp(request);
        boolean isAuthEndpoint = request.getRequestURI().startsWith("/api/v1/auth/login")
                || request.getRequestURI().startsWith("/api/v1/auth/forgot-password");

        String bucketKey = (isAuthEndpoint ? "auth:" : "api:") + clientIp;
        int limit = isAuthEndpoint ? AUTH_LIMIT : GENERAL_LIMIT;

        Bucket bucket = bucketCache.get(bucketKey,
                k -> Bucket.builder()
                        .addLimit(Bandwidth.builder()
                                .capacity(limit)
                                .refillIntervally(limit, WINDOW)
                                .build())
                        .build());

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            log.warn("Rate limit dépassé pour ip={} endpoint={}", clientIp, request.getRequestURI());
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write(objectMapper.writeValueAsString(Map.of(
                    "success", false,
                    "error", Map.of(
                            "code", "RATE_LIMIT_EXCEEDED",
                            "message", "Trop de requêtes. Réessayez dans une minute.",
                            "timestamp", Instant.now().toString(),
                            "path", request.getRequestURI(),
                            "requestId", UUID.randomUUID().toString()
                    )
            )));
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        if (trustProxy) {
            String xForwardedFor = request.getHeader("X-Forwarded-For");
            if (xForwardedFor != null && !xForwardedFor.isBlank()) {
                return xForwardedFor.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }
}
