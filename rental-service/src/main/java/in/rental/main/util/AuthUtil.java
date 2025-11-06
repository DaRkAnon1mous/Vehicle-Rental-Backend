package in.rental.main.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AuthUtil {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    public Long getUserIdFromRequest(HttpServletRequest request) {
        String token = extractToken(request);
        return token != null ? jwtTokenUtil.extractUserId(token) : null;
    }

    public String getUserRoleFromRequest(HttpServletRequest request) {
        String token = extractToken(request);
        return token != null ? jwtTokenUtil.extractUserRole(token) : null;
    }

    public boolean isRenterOrAdmin(HttpServletRequest request) {
        String role = getUserRoleFromRequest(request);
        return "RENTER".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role);
    }

    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}
