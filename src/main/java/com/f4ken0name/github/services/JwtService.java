package com.f4ken0name.github.services;

import com.f4ken0name.github.models.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {

    private final TokenBlacklist tokenBlacklist;
    private final String secretKey;
    private final long jwtExpiration;

    public JwtService(
            @Value("${jwt.secret}") String secretKey,
            @Value("${jwt.expiration}") long jwtExpiration,
            TokenBlacklist tokenBlacklist) {

        if (secretKey == null || secretKey.length() < 32) {
            throw new IllegalArgumentException("JWT secret must be at least 32 chars long");
        }
        this.secretKey = secretKey;
        this.jwtExpiration = jwtExpiration;
        this.tokenBlacklist = tokenBlacklist;
    }

    public String generateToken(User user) {
        Long ownerId = user.getOwner() != null ? user.getOwner().getId() : null;
        if (ownerId == null) {
            System.out.println("Warning: User " + user.getUsername() + " does not have an associated Owner.");
        }

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("ownerId", ownerId)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    public Long extractOwnerId(String token) {
        return extractClaim(token, claims -> claims.get("ownerId", Long.class));
    }
    public boolean isTokenValid(String token, UserDetails userDetails) {
        String username = extractUsername(token);
        return (username != null && username.equals(userDetails.getUsername()))
                && !isTokenExpired(token)
                && !tokenBlacklist.isBlacklisted(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        try {
            byte[] keyBytes = Decoders.BASE64.decode(secretKey);
            return Keys.hmacShaKeyFor(keyBytes);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JWT secret key", e);
        }
    }
}