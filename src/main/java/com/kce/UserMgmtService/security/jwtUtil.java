package com.kce.UserMgmtService.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

@Component
public class jwtUtil {

    private final SecretKey key;
    private final int expiryMinutes;

    public jwtUtil(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiry.minutes:60}") int expiryMinutes
    ) {
        if (secret == null || secret.length() < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 characters");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiryMinutes = expiryMinutes;
    }
public String generateToken(String email) {
    // fallback if any old code calls this
    return generateToken(email, "USER");
}
   public String generateToken(String email, String role) {
    Instant now = Instant.now();
    Instant exp = now.plus(expiryMinutes, ChronoUnit.MINUTES);

    String normalizedRole = normalizeRole(role); // gives ROLE_CLERK etc.

    return Jwts.builder()
            .subject(email)

            // ✅ Add multiple keys so any service can read it
            .claim("role", normalizedRole)                      // single
            .claim("roles", List.of(normalizedRole))            // list
            .claim("authorities", List.of(normalizedRole))      // list

            .issuedAt(Date.from(now))
            .expiration(Date.from(exp))
            .signWith(key)
            .compact();
}


    public boolean isValid(String token) {
        try {
            Claims claims = parseAllClaims(token);
            Date exp = claims.getExpiration();
            return exp != null && exp.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    public String extractEmail(String token) {
        return parseAllClaims(token).getSubject();
    }

    // optional helper if you ever need it in UserMgmt service
    public List<String> extractRoles(String token) {
        Claims c = parseAllClaims(token);
        Object roles = c.get("roles");
        if (roles instanceof List<?> list) {
            return list.stream().map(String::valueOf).toList();
        }
        Object role = c.get("role");
        if (role != null) return List.of(String.valueOf(role));
        return List.of();
    }

    private String normalizeRole(String role) {
        if (role == null) return "ROLE_USER";
        String r = role.trim().toUpperCase();
        if (!r.startsWith("ROLE_")) r = "ROLE_" + r;
        return r;
    }

    private Claims parseAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
