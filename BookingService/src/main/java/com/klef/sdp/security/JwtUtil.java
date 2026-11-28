package com.klef.sdp.security;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String SECRET;

    // Get username/email from JWT
    public String extractUsername(String token) {

        return getClaims(token)
                .getSubject();
    }

    // Get role from JWT
    public String extractRole(String token) {

        return getClaims(token)
                .get("role", String.class);
    }

    // Validate JWT
    public boolean validateToken(String token) {

        try {

            Claims claims = getClaims(token);

            // Check expiration
            return claims.getExpiration()
                    .after(new Date());

        } catch (Exception e) {

            return false;
        }
    }

    // Extract claims from JWT
    private Claims getClaims(String token) {

        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .setAllowedClockSkewSeconds(30)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Create signing key
    private Key getSigningKey() {

        return Keys.hmacShaKeyFor(
                SECRET.getBytes()
        );
    }
}