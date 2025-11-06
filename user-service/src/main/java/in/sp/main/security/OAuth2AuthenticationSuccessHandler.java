package in.sp.main.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import in.sp.main.JwtUtil.JwtUtil;
import in.sp.main.model.Role;
import in.sp.main.model.User;
import in.sp.main.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    public OAuth2AuthenticationSuccessHandler(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
        OAuth2User oauthUser = oauthToken.getPrincipal();

        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");

        User user = userRepository.findByEmail(email).orElseGet(() -> {
            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name != null ? name : email);
            newUser.setPassword("");
            newUser.setRole(Role.USER);
            newUser.setRenter(true);
            return userRepository.save(newUser);
        });

        String jwt = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getId());

        // Hardcode frontend redirect (local dev fix)
        String redirectUrl = "http://localhost:5173/oauth-success";
        response.sendRedirect(redirectUrl + "?token=" + jwt + "&role=" + user.getRole().name() + "&userId=" + user.getId());
    }

}