package in.sp.main.util;

import io.jsonwebtoken.SignatureAlgorithm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import in.sp.main.JwtUtil.JwtUtil;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "testSecretKey");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", 1000 * 60 * 60); // 1 hour
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtUtil.generateToken("user@example.com", "USER", 123L);

        assertNotNull(token);
        assertEquals("user@example.com", jwtUtil.extractUsername(token));
        assertFalse(jwtUtil.isTokenExpired(token));
        assertEquals("USER", jwtUtil.extractRole(token));
        assertEquals(123L, jwtUtil.extractUserId(token));
        assertTrue(jwtUtil.validateToken(token, "user@example.com"));
    }

    @Test
    void isTokenExpired_shouldReturnTrueForExpiredToken() throws InterruptedException {
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", 1L); // 1 ms
        String token = jwtUtil.generateToken("expired@example.com", "USER", 1L);
        Thread.sleep(10L); // Wait a bit for it to expire
        assertTrue(jwtUtil.isTokenExpired(token));
    }

    @Test
    void extractClaim_invalidToken() {
        assertThrows(Exception.class, () -> jwtUtil.extractUsername("invalid.token.value"));
    }

    @Test
    void validateToken_wrongUsername() {
        String token = jwtUtil.generateToken("user@example.com", "USER", 123L);
        assertFalse(jwtUtil.validateToken(token, "other@example.com"));
    }
}