package org.example.b2.security.jwt;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.example.b2.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtProvider {
    @Value("${JWT_SECRET_KEY}")
    private String secret;
    @Value("${jwt.ex}")
    private long exp;
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(secret.getBytes());
    }
    private String generateToken(User user) {
     return Jwts.builder().subject(user.getUsername())
             .issuedAt(new Date())
             .signWith(getSecretKey())
             .expiration(new Date(System.currentTimeMillis() + exp))
             .claim("role", user.getRole())
        .compact();

    }
    public String extractUsername(String token) {
        return Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload().getSubject();
    }
    public boolean validateToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSecretKey())
                    .build()
                    .parseSignedClaims(token) !=null;
        } catch (ExpiredJwtException e) {
            throw new JwtException("Expired JWT Token");
        } catch (SignatureException e) {
            throw new JwtException("Invalid JWT Signature");
        } catch (MalformedJwtException e) {
            throw new JwtException("Invalid JWT Token");
        }
    }
}
