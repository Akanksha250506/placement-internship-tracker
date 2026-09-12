package com.placementtracker.backend.security;

import com.placementtracker.backend.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    private final SecretKey signingKey;
    private final long expirationMillis;

    public JwtUtil(@Value("${app.jwt.secret:change-this-development-secret-key-to-at-least-32-bytes}") String secret,
            @Value("${app.jwt.expiration-ms:86400000}") long expirationMillis) {
        signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMillis = expirationMillis;
    }

    public String generateToken(Long id, String email, Role role) {
        Date now = new Date();
        return Jwts.builder().subject(email).claim("id", id).claim("email", email).claim("role", role.name())
                .issuedAt(now).expiration(new Date(now.getTime() + expirationMillis)).signWith(signingKey).compact();
    }

    public String extractEmail(String token) {
        return parse(token).getSubject();
    }

    public boolean isValid(String token, String email) {
        try {
            return email.equals(extractEmail(token)) && !parse(token).getExpiration().before(new Date());
        } catch (RuntimeException exception) {
            return false;
        }
    }

    private Claims parse(String token) {
        return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
    }
}
