package com.nexustel.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnClass(OncePerRequestFilter.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ServiceAuthFilter extends OncePerRequestFilter {
    private final ObjectMapper objectMapper;
    private final boolean enabled;
    private final String internalToken;
    private final List<String> publicPaths;

    public ServiceAuthFilter(ObjectMapper objectMapper, Environment env) {
        this.objectMapper = objectMapper;
        this.enabled = env.getProperty("tbs.security.enabled", Boolean.class, true);
        this.internalToken = env.getProperty("tbs.internal-token", "tbs-internal-dev-token");
        List<String> paths = new ArrayList<>();
        for (int i = 0; i < 32; i++) {
            String path = env.getProperty("tbs.security.public-paths[" + i + "]");
            if (path == null || path.isBlank()) {
                break;
            }
            paths.add(path.trim());
        }
        this.publicPaths = paths;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!enabled || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }
        String path = request.getRequestURI();
        if (path.startsWith("/internal/")) {
            String token = request.getHeader(AuthHeaders.INTERNAL);
            if (token == null || !token.equals(internalToken)) {
                write(response, 401, "Access denied. No authentication token provided.");
                return;
            }
            filterChain.doFilter(request, response);
            return;
        }
        if (path.startsWith("/api/") && !isPublic(request.getMethod(), path)) {
            String userId = request.getHeader(AuthHeaders.USER_ID);
            if (userId == null || userId.isBlank()) {
                write(response, 401, "Access denied. No authentication token provided.");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isPublic(String method, String path) {
        String key = method.toUpperCase() + " " + path;
        return publicPaths.stream().anyMatch(key::equals);
    }

    private void write(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        objectMapper.writeValue(response.getOutputStream(), ErrorBody.of(status, message));
    }
}
