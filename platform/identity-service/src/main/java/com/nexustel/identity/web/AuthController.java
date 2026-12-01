package com.nexustel.identity.web;

import com.nexustel.common.RequestAuth;
import com.nexustel.common.dto.UserSummary;
import com.nexustel.identity.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        return ResponseEntity.status(201).body(authService.register(body));
    }

    @PostMapping("/api/auth/login")
    public Map<String, Object> login(@RequestBody Map<String, Object> body) {
        return authService.login(body);
    }

    @PostMapping("/api/auth/reset-password")
    public Map<String, Object> reset(@RequestBody Map<String, Object> body) {
        return authService.reset(body);
    }

    @GetMapping("/api/auth/me")
    public Map<String, Object> me(HttpServletRequest request) {
        return authService.me(RequestAuth.userId(request));
    }

    @GetMapping("/internal/users/{id}")
    public UserSummary internalUser(@PathVariable String id) {
        return authService.requireForToken(id);
    }

    @GetMapping("/internal/users/search")
    public List<UserSummary> search(@RequestParam("q") String q) {
        return authService.search(q);
    }

    @PostMapping("/internal/users/batch")
    public List<UserSummary> batch(@RequestBody List<String> ids) {
        return authService.batch(ids);
    }
}
