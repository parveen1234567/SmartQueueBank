package com.smartqueue.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.smartqueue.entity.Role;

class JwtUtilTest {

    private static final String SECRET = "unit-test-secret-key-with-at-least-32-characters";

    @Test
    void generatedTokenIsValidAndContainsClaims() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);
        String token = jwtUtil.generateToken("user@bank.com", Role.STAFF, 7L);

        assertTrue(jwtUtil.isValid(token));
        assertEquals("user@bank.com", jwtUtil.getEmail(token));
        assertEquals("STAFF", jwtUtil.getRole(token));
        assertEquals(7L, jwtUtil.getUserId(token));
    }

    @Test
    void tamperedTokenIsRejected() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 60_000);
        String token = jwtUtil.generateToken("user@bank.com", Role.CUSTOMER, 1L);
        assertFalse(jwtUtil.isValid(token + "x"));
        assertFalse(jwtUtil.isValid("not-a-jwt"));
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        String token = new JwtUtil(SECRET, 60_000).generateToken("a@b.com", Role.ADMIN, 2L);
        JwtUtil other = new JwtUtil("a-completely-different-secret-key-32-characters", 60_000);
        assertFalse(other.isValid(token));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, -1000);
        String token = jwtUtil.generateToken("a@b.com", Role.CUSTOMER, 3L);
        assertFalse(jwtUtil.isValid(token));
    }
}
