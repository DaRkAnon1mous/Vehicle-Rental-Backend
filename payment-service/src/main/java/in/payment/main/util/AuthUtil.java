package in.payment.main.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class AuthUtil {

    private final String jwtSecret;

    public AuthUtil(@Value("${jwt.secret}") String jwtSecret) {
        this.jwtSecret = jwtSecret;
    }

    public Long getUserIdFromToken(HttpServletRequest request) {
        String token = extractToken(request);
        Claims claims = getClaims(token);
        return claims.get("userId", Long.class);
    }

    public String getRoleFromToken(HttpServletRequest request) {
        String token = extractToken(request);
        Claims claims = getClaims(token);
        return claims.get("role", String.class);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new RuntimeException("Missing or invalid Authorization header");
        }
        return header.substring(7);
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
    }
}
