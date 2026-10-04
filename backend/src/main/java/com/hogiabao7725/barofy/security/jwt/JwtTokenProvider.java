package com.hogiabao7725.barofy.security.jwt;

import com.hogiabao7725.barofy.config.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtTokenProvider {

    private final JwtProperties jwtProperties;
    private final SecretKey signingKey;

    public JwtTokenProvider(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
        byte[] keyBytes = Decoders.BASE64URL.decode(jwtProperties.secret());
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a JWT containing the user's email and role.
     */
    public String generateToken(TokenClaims claims) {
        Instant now = Instant.now();
        Instant expiration = now.plus(jwtProperties.accessExpiration());

        return Jwts.builder()
                .subject(claims.userId().toString())
                .claim("email", claims.email())
                .claim("role", claims.role())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiration))
                .signWith(signingKey)
                .compact();
    }

    /**
     * Validates and parses the JWT token to extract claims (payload).
     * <p>
     * Will throw JwtException if the token is invalid or expired.
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Calculates the remaining lifetime of the JWT token.
     * <p>
     * Returns Duration. ZERO if token is expired.
     */
    public Duration getRemainingTtl(String token) {
        try {
            Claims claims = parseToken(token);
            return Duration.between(Instant.now(), claims.getExpiration().toInstant());
        } catch (JwtException ex) {
            return Duration.ZERO;
        }
    }
}
