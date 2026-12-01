package com.nexustel.gateway;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexustel.common.AuthHeaders;
import com.nexustel.common.ErrorBody;
import com.nexustel.common.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;
    private final WebClient webClient;
    private final String internalToken;

    public JwtAuthFilter(JwtService jwtService,
                         ObjectMapper objectMapper,
                         @org.springframework.beans.factory.annotation.Qualifier("loadBalancedWebClient") WebClient webClient,
                         @Value("${tbs.internal-token}") String internalToken) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
        this.webClient = webClient;
        this.internalToken = internalToken;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        HttpMethod method = exchange.getRequest().getMethod();
        var request = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove(AuthHeaders.USER_ID);
                    headers.remove(AuthHeaders.USER_ROLE);
                    headers.remove(AuthHeaders.INTERNAL);
                })
                .build();
        if (isPublic(method, path)) {
            return chain.filter(exchange.mutate().request(request).build());
        }
        String header = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            return write(exchange, 401, "Access denied. No authentication token provided.");
        }
        Claims claims;
        try {
            claims = jwtService.parse(header.substring(7));
        } catch (Exception ex) {
            return write(exchange, 401, "Invalid or expired authentication token.");
        }
        String userId = claims.get("id", String.class);
        String role = claims.get("role", String.class);
        if (userId == null || role == null) {
            return write(exchange, 401, "Invalid or expired authentication token.");
        }
        return webClient.get()
                .uri("http://identity-service/internal/users/{id}", userId)
                .header(AuthHeaders.INTERNAL, internalToken)
                .retrieve()
                .onStatus(status -> status.value() == 401 || status.value() == 403, response ->
                        response.bodyToMono(String.class).defaultIfEmpty("").flatMap(body -> {
                            String message = messageOf(body, response.statusCode().value());
                            return Mono.error(new GatewayAuthException(response.statusCode().value(), message));
                        }))
                .toBodilessEntity()
                .then(Mono.defer(() -> {
                    var authed = request.mutate()
                            .header(AuthHeaders.USER_ID, userId)
                            .header(AuthHeaders.USER_ROLE, role)
                            .build();
                    return chain.filter(exchange.mutate().request(authed).build());
                }))
                .onErrorResume(GatewayAuthException.class, ex -> write(exchange, ex.status, ex.getMessage()));
    }

    private boolean isPublic(HttpMethod method, String path) {
        if ("/api/health".equals(path)) {
            return true;
        }
        if (method == HttpMethod.GET && "/api/plans".equals(path)) {
            return true;
        }
        if (method == HttpMethod.POST && ("/api/auth/login".equals(path)
                || "/api/auth/register".equals(path)
                || "/api/auth/reset-password".equals(path))) {
            return true;
        }
        return false;
    }

    private String messageOf(String body, int status) {
        try {
            var node = objectMapper.readTree(body);
            if (node.hasNonNull("message")) {
                return node.get("message").asText();
            }
        } catch (Exception ignored) {
            // fall through
        }
        return status == 403
                ? "Your account is inactive. Please contact support."
                : "The user belonging to this token no longer exists.";
    }

    private Mono<Void> write(ServerWebExchange exchange, int status, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.valueOf(status));
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(ErrorBody.of(status, message));
        } catch (JsonProcessingException e) {
            bytes = ("{\"success\":false,\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100;
    }

    private static final class GatewayAuthException extends RuntimeException {
        private final int status;

        private GatewayAuthException(int status, String message) {
            super(message);
            this.status = status;
        }
    }
}
