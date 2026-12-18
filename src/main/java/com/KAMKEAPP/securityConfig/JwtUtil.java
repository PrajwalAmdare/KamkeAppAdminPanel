/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.jsonwebtoken.Claims
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.SignatureAlgorithm
 *  org.springframework.security.core.userdetails.UserDetails
 *  org.springframework.stereotype.Component
 */
package com.KAMKEAPP.securityConfig;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    private final String SECRET_KEY = "KAMKEAPP";

    public String generateToken(UserDetails userDetails) {
        return Jwts.builder().setSubject(userDetails.getUsername()).setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis() + 2592000000L)).signWith(SignatureAlgorithm.HS256, "KAMKEAPP").compact();
    }

    public String generateToken(String username) {
        return Jwts.builder().setSubject(username).setIssuedAt(new Date()).setExpiration(new Date(System.currentTimeMillis() + 2592000000L)).signWith(SignatureAlgorithm.HS256, "KAMKEAPP").compact();
    }

    public String generateToken(String username, Long userId, String role) {
        Map<String, Object> claims = new HashMap<String, Object>();
        if (userId != null) {
            claims.put("userId", userId);
        }
        if (role != null) {
            claims.put("role", role);
        }
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 2592000000L))
                .signWith(SignatureAlgorithm.HS256, "KAMKEAPP")
                .compact();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        String username = this.extractUsername(token);
        return username.equals(userDetails.getUsername()) && !this.isTokenExpired(token);
    }

    public String extractUsername(String token) {
        return this.extractClaim(token, Claims::getSubject);
    }

    public Long extractUserId(String token) {
        Claims claims = this.extractAllClaims(token);
        Object raw = claims.get("userId");
        if (raw instanceof Number) {
            return ((Number) raw).longValue();
        }
        if (raw instanceof String && !((String) raw).trim().isEmpty()) {
            try {
                return Long.valueOf(((String) raw).trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    public String extractRole(String token) {
        Claims claims = this.extractAllClaims(token);
        Object raw = claims.get("role");
        return raw != null ? raw.toString() : null;
    }

    public Date extractExpiration(String token) {
        return this.extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = this.extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return (Claims)Jwts.parser().setSigningKey("KAMKEAPP").parseClaimsJws(token).getBody();
    }

    private boolean isTokenExpired(String token) {
        return this.extractExpiration(token).before(new Date());
    }
}

