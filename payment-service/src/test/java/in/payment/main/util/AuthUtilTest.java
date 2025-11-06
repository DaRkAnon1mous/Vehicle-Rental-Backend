package in.payment.main.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthUtilTest {

    AuthUtil authUtil;
    String secret = "mysecretkey12345";

    @BeforeEach
    void setup() {
        authUtil = new AuthUtil(secret);
    }

    String generateToken(Long userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userId.toString())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    @Test
    void getUserIdFromToken_works() {
        String token = generateToken(99L, "USER");
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("Authorization")).thenReturn("Bearer " + token);
        assertEquals(99L, authUtil.getUserIdFromToken(req));
    }

    @Test
    void getRoleFromToken_works() {
        String token = generateToken(77L, "ADMIN");
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("Authorization")).thenReturn("Bearer " + token);
        assertEquals("ADMIN", authUtil.getRoleFromToken(req));
    }

    @Test
    void getUserIdFromToken_missingHeader_throws() {
        HttpServletRequest req = mock(HttpServletRequest.class);
        when(req.getHeader("Authorization")).thenReturn(null);
        assertThrows(RuntimeException.class, () -> authUtil.getUserIdFromToken(req));
    }
}