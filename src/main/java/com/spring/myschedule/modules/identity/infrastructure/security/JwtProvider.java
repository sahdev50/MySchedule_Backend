package com.spring.myschedule.modules.identity.infrastructure.security;

import com.spring.myschedule.modules.identity.domain.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Purpose: Cryptographic token processing factory.
 * Design Pattern: Strategy/Factory Pattern for encryption claims.
 * Security: Uses strong externalized key seeds with configurable temporal lifespans.
 */
@Component
public class JwtProvider {

    private final SecretKey secretKey;
    private final long tokenValidityInMilliseconds;

    public JwtProvider(
            @Value("${security.jwt.token.secret-key:EnterpriseSecretSigningKeyMustBeAtLeast256BitsLongForHMACSHA256SignatureVerification}") String secret,
            @Value("${security.jwt.token.expire-length:900000}") long validity) { // Default: 15 minutes
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.tokenValidityInMilliseconds = validity;
    }

    public String createToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", user.getRoles().stream().map(r -> r.getName().name()).collect(Collectors.toList()));
        claims.put("userId", user.getId().toString());
        claims.put("firstName", user.getFirstName());

        Date now = new Date();
        Date validity = new Date(now.getTime() + this.tokenValidityInMilliseconds);

        return Jwts.builder()
                .claims(claims)
                .subject(user.getEmail())
                .issuedAt(now)
                .expiration(validity)
                .signWith(secretKey)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getUsername(String token) {
        return Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload().getSubject();
    }

    @SuppressWarnings("unchecked")
    public java.util.List<String> getRoles(String token) {
        Claims claims = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token).getPayload();
        return claims.get("roles", java.util.List.class);
    }
}
