package com.nexustel.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtService {
    private final SecretKey key;
    private final long ttlSeconds;

    public JwtService(
            @Value("${tbs.jwt.secret}") String secret,
            @Value("${tbs.jwt.expires-in:7d}") String expiresIn) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            byte[] padded = new byte[32];
            System.arraycopy(bytes, 0, padded, 0, bytes.length);
            bytes = padded;
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.ttlSeconds = parseTtl(expiresIn);
    }

    public String issue(String id, String role) {
        Instant now = Instant.now();
        return Jwts.builder()
                .claim("id", id)
                .claim("role", role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(ttlSeconds)))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    private static long parseTtl(String raw) {
        String value = raw == null ? "7d" : raw.trim();
        if (value.endsWith("d")) {
            return Long.parseLong(value.substring(0, value.length() - 1)) * 86400L;
        }
        if (value.endsWith("h")) {
            return Long.parseLong(value.substring(0, value.length() - 1)) * 3600L;
        }
        return Long.parseLong(value);
    }
}
