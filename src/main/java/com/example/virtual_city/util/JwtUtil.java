package com.example.virtual_city.util;

import com.example.virtual_city.model.User;
import com.example.virtual_city.service.TokenService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.*;

@Component
public class JwtUtil {

    private static final String SECRET_KEY = "your_secret_key_your_secret_key_your"; // Minimum 32 characters

    public JwtUtil(TokenService tokenService) {
        // Reserved for potential future use (injection)
    }

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    public Key getSecretKey() {
        return getSigningKey(); // Useful for WebSocket config or other filters
    }

    /**
     * ✅ Generates token for User entity
     * Adds:
     * - authorities (role list, including fallback for ROLE_SUPER_ADMIN)
     * - adminId (if exists)
     * - permissions (if exists)
     */
    public String generateToken(User user) {
        String role = user.getRole().getName();  // e.g., ROLE_ADMIN, ROLE_SUPER_ADMIN

        List<String> authorities = new ArrayList<>();
        authorities.add(role);

        // ✅ Fallback: SUPER_ADMIN can also access ROLE_ADMIN protected routes
        if ("ROLE_SUPER_ADMIN".equals(role)) {
            authorities.add("ROLE_ADMIN");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("authorities", authorities);

        if (user.getAdminId() != null) {
            claims.put("adminId", user.getAdminId());
        }

        if (user.getAllowedModules() != null) {
            claims.put("permissions", user.getAllowedModules());
        }

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getEmail()) // or user.getUsername()
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * ✅ Overloaded version with extra claims and UserDetails
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // 1 hour
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    public boolean isTokenExpired(String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractAdminId(String token) {
        return extractAllClaims(token).get("adminId", String.class);
    }

    public List<String> extractPermissions(String token) {
        Claims claims = extractAllClaims(token);
        Object permissionsObj = claims.get("permissions");
        if (permissionsObj instanceof List<?>) {
            return (List<String>) permissionsObj;
        }
        return Collections.emptyList();
    }

    public String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7); // Removes "Bearer " part
        }
        throw new IllegalArgumentException("Missing or invalid Authorization header");
    }
}
