package in.booking.main.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class AuthUtil {

    private static final Logger logger = LoggerFactory.getLogger(AuthUtil.class);

    @Value("${jwt.secret}")
    private String jwtSecret;


    public Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(jwtSecret)
                .parseClaimsJws(token)
                .getBody();
    }

    public Long getUserIdFromToken(HttpServletRequest request) {
        Claims claims = extractClaims(request);
        Object userIdObj = claims.get("userId");
        if (userIdObj == null) {
            throw new RuntimeException("User ID not found in token");
        }
        if (userIdObj instanceof Integer) {
            return ((Integer) userIdObj).longValue();
        } else if (userIdObj instanceof Long) {
            return (Long) userIdObj;
        } else if (userIdObj instanceof String) {
            return Long.parseLong((String) userIdObj);
        } else {
            throw new RuntimeException("Invalid userId claim type: " + userIdObj.getClass());
        }
    }

    public String getRoleFromToken(HttpServletRequest request) {
        Claims claims = extractClaims(request);
        return claims.get("role", String.class);
    }

    private Claims extractClaims(HttpServletRequest request) {
        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            logger.warn("Missing or invalid Authorization header");
            throw new RuntimeException("Missing or invalid Authorization header");
        }

        String token = header.substring(7);
        return getClaims(token);
    }
}
