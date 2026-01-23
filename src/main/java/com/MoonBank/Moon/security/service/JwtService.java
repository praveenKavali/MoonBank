package com.MoonBank.Moon.security.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;

/**
 * It is responsible for handling JSON Web Token(JWT) operations.
 * this service provide utility methods like generateToken, expiration logic
 */
@Component
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Generates token
     *
     * @param email to generate a token
     * @return String token for filter operations
     * subject - email will be subject
     * issuedAt - current time
     * expiration - 10 minutes from now
     * claims - accept hashmap
     * singWith - use getKey() method to sign the token
     */
    public String generateToken(String email) {
        HashMap<String, Object> claim = new HashMap<>();
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 10))
                .claims(claim)
                .signWith(getKey())
                .compact();
    }

    /**
     * Retrieves the signing key for JWT operations.
     * <p>
     * The secret key is stored as a Base64-encoded string. This method decodes
     * the string into raw bytes and generates a secure HMAC-SHA key using
     * {@link io.jsonwebtoken.security.Keys}.
     *
     * @return Key object used for signing and validating JWT tokens
     */
    public Key getKey() {
        byte[] keyByte = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyByte);
    }

    /**
     * Retrieves the secret key for JWT operation.
     * <p>
     * getKey() encode a raw bytes
     * initiate a new secretKeySpec provide the raw bites and algorithm as 'HmacSHA256'
     *
     * @return secretKey for claims and extract username
     */
    public SecretKey getSecretKey() {
        byte[] keyByte = getKey().getEncoded();
        return new SecretKeySpec(keyByte, "HmacSHA256");
    }

    /**
     * Retrieves the claims for JWT operation.
     * <p>
     *
     * @param token used to get claims
     * @return clams for extract username and for expiration
     */
    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Retrieves the username for JWT filter operation.
     *
     * @return username from get claims used for filter operations.
     */
    public String extractUsername(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * verify the validation to check if the token is expired or not
     *
     * @param email       check any email present in database
     * @param userDetails taken from database to check with email
     * @param token       to see it is expired or not
     * @return a boolean for validation
     */
    public boolean validateToken(String email, UserDetails userDetails, String token) {
        return email.equals(userDetails.getUsername()) && !isExpired(token);
    }

    /**
     * verify the expiration of the token
     *
     * @param token check it is expired or not
     * @return a boolean for validation
     */
    public boolean isExpired(String token) {
        return getClaims(token).getExpiration().before(new Date(System.currentTimeMillis()));
    }
}
