package com.order.projects.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

    private Algorithm getAlgorithm() {
        return Algorithm.HMAC256(secretKey);
    }

    public String generateToken(UserDetails userDetails) {
        return JWT.create()
                .withSubject(userDetails.getUsername())
                .withIssuedAt(new Date())
                .withExpiresAt(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .withClaim("role", userDetails.getAuthorities().stream()
                        .findFirst()
                        .map(Object::toString)
                        .orElse(null))
                .sign(getAlgorithm());
    }

    public String extractUsername(String token) {
        return extractClaim(token).getSubject();
    }

    public String extractRole(String token) {
        return extractClaim(token).getClaim("role").asString();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            DecodedJWT jwt = extractClaim(token);

            return jwt.getSubject().equals(userDetails.getUsername())
                    && jwt.getExpiresAt().after(new Date());

        } catch (JWTVerificationException e) {
            return false;
        }
    }

    private DecodedJWT extractClaim(String token) {
        return JWT.require(getAlgorithm())
                .build()
                .verify(token);
    }
}
