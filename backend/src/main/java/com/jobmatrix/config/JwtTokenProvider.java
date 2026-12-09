package com.jobmatrix.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Set;

/**
 * Generates and validates JWTs for authentication.
 *
 * <p>Token format (HS512):
 * <ul>
 *   <li>Subject (sub): username</li>
 *   <li>Claim "authorities": set of role names (e.g. ["ROLE_CANDIDATE"])</li>
 *   <li>Expiration (exp): now + {@code jobmatrix.app.jwtExpirationMs}</li>
 * </ul>
 *
 * <p>The secret key is read from the environment variable {@code JWT_SECRET}
 * (via Spring property {@code jobmatrix.app.jwtSecret}). It must be at least
 * 64 bytes for HS512. A short secret will cause a runtime error on startup.
 *
 * <p>This class is stateless - it does not track issued tokens or revoke them.
 * For a production system you would add a token blacklist (e.g. Redis) for
 * logout/revocation support.
 */
@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long tokenExpirationMs;

    public JwtTokenProvider(@Value("${jobmatrix.app.jwtSecret}") String secretKey,
                            @Value("${jobmatrix.app.jwtExpirationMs}") long tokenExpirationMs) {
        this.secretKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.tokenExpirationMs = tokenExpirationMs;
    }

    public String generateToken(String username, Set<String> authorities) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + tokenExpirationMs);

        return Jwts.builder()
                .subject(username)
                .claim("authorities", authorities)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}