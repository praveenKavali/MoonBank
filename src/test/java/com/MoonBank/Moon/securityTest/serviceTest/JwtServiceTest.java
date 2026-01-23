package com.MoonBank.Moon.securityTest.serviceTest;

import com.MoonBank.Moon.security.service.JwtService;
import com.MoonBank.Moon.user.entity.UserInfo;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtServiceTest {

    private JwtService jwtService;
    String secretKey;
    @BeforeEach
    void setUp(){
        jwtService = new JwtService();
        secretKey = "q8VnYw7hZk2t9Jf3xL1uQm5rT8aWz4eH6pR9sU2vX0yC3dF7gK1jM8nB5oQ4tZ2c";
        ReflectionTestUtils.setField(jwtService, "secretKey", secretKey);
    }

    /**
     * Logic test for token generator.
     * This ensures token is valid for ten minutes and token is generating*/
    @Test
    void generateToken() {
        String email = "praveen@gmail.com";
        String generatedToken = jwtService.generateToken(email);
        assertNotNull(generatedToken);
        Claims claims = Jwts.parser()
                        .verifyWith(jwtService.getSecretKey())
                                .build()
                .parseSignedClaims(generatedToken).getPayload();
        assertEquals(email, claims.getSubject());
        long exipiration = claims.getExpiration().getTime();
        long issued = claims.getIssuedAt().getTime();
        assertEquals(600000, exipiration-issued);
        //verify(jwtService).generateToken(email);
    }

    //Validating the token ensure the token is not expired.
    @Test
    void validateToken() {
        String email = "praveen@gmail.com";
        String generatedToken = jwtService.generateToken(email);
        UserDetails user = UserInfo.builder()
                .email(email).build();
        boolean result = jwtService.validateToken(email, user, generatedToken);
        assertTrue(result);
    }

    @Test
    void isExpired() {
        String email = "praveen@gmail.com";
        String generatedToken = jwtService.generateToken(email);
        boolean result = jwtService.isExpired(generatedToken);
        assertFalse(result);
    }
}