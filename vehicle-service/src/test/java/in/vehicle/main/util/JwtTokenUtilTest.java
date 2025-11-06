package in.vehicle.main.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.impl.DefaultClaims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenUtilTest {

    JwtTokenUtil jwtTokenUtil;

    String secret = "testsecret1234567890";

    @BeforeEach
    void setup() {
        jwtTokenUtil = new JwtTokenUtil();
        ReflectionTestUtils.setField(jwtTokenUtil, "secret", secret);
    }

    String generateTestToken(String username, Long userId, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("role", role);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 60000))
                .signWith(SignatureAlgorithm.HS256, secret)
                .compact();
    }

    @Test
    void extractUsername_works() {
        String token = generateTestToken("user@example.com", 99L, "RENTER");
        assertEquals("user@example.com", jwtTokenUtil.extractUsername(token));
    }

    @Test
    void extractUserId_works() {
        String token = generateTestToken("user@example.com", 99L, "RENTER");
        assertEquals(99L, jwtTokenUtil.extractUserId(token));
    }

    @Test
    void extractUserRole_works() {
        String token = generateTestToken("user@example.com", 99L, "RENTER");
        assertEquals("RENTER", jwtTokenUtil.extractUserRole(token));
    }

    @Test
    void isTokenValid_true() {
        String token = generateTestToken("user@example.com", 99L, "RENTER");
        assertTrue(jwtTokenUtil.isTokenValid(token, "user@example.com"));
    }

    @Test
    void isTokenValid_false_forWrongUsername() {
        String token = generateTestToken("user@example.com", 99L, "RENTER");
        assertFalse(jwtTokenUtil.isTokenValid(token, "other@example.com"));
    }

    @Test
    void extractClaim_invalidToken_throws() {
        assertThrows(Exception.class, () -> jwtTokenUtil.extractUsername("bad.token.value"));
    }
}
