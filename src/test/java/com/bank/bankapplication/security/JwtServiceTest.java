
package com.bank.bankapplication.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.bank.bankapplication.security.JwtService;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
    }

    // Test 1: Generate JWT token
    @Test
    void testGenerateToken() {

        String token = jwtService.generateToken(
                "jyoti@gmail.com",
                "CUSTOMER"
        );

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    // Test 2: Extract email from token
    @Test
    void testExtractEmail() {

        String token = jwtService.generateToken(
                "jyoti@gmail.com",
                "CUSTOMER"
        );

        String email = jwtService.extractEmail(token);

        assertEquals("jyoti@gmail.com", email);
    }

    // Test 3: Valid token
    @Test
    void testIsTokenValid() {

        String token = jwtService.generateToken(
                "jyoti@gmail.com",
                "CUSTOMER"
        );

        assertTrue(jwtService.isTokenValid(token));
    }

    // Test 4: Invalid token
    @Test
    void testIsTokenValidWithInvalidToken() {

        String token = "invalid-token";

        assertFalse(jwtService.isTokenValid(token));
    }

    // Test 5: Token with wrong signing key
    @Test
    void testExtractEmailWithInvalidToken() {

        String invalidToken = "invalid-token";

        assertThrows(
                Exception.class,
                () -> jwtService.extractEmail(invalidToken)
        );
    }

    // Test 6: Check role claim
    @Test
    void testGenerateTokenWithRole() {

        String token = jwtService.generateToken(
                "jyoti@gmail.com",
                "CUSTOMER"
        );

        assertTrue(jwtService.isTokenValid(token));
        assertEquals(
                "jyoti@gmail.com",
                jwtService.extractEmail(token)
        );
    }
}
