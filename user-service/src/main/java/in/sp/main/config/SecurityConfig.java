package in.sp.main.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import in.sp.main.JwtUtil.JwtUtil;
import in.sp.main.repository.UserRepository;
import in.sp.main.security.CustomUserDetailsService;
import in.sp.main.security.JwtRequestFilter;
import in.sp.main.security.OAuth2AuthenticationSuccessHandler;


@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @Autowired
    private JwtRequestFilter jwtRequestFilter;
    
//    @Autowired
//    private AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler(UserRepository userRepository, JwtUtil jwtUtil) {
        return new OAuth2AuthenticationSuccessHandler(userRepository, jwtUtil);
    }
    
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http) throws Exception {
        return http.getSharedObject(AuthenticationManagerBuilder.class)
                   .userDetailsService(customUserDetailsService)
                   .passwordEncoder(passwordEncoder())
                   .and()
                   .build();
    }
    
    

    @Bean
    public SecurityFilterChain filterChain(
        HttpSecurity http,
        AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler
    ) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(requests -> requests
            		.requestMatchers(
            			    "/api/users/register", "/api/users/login", "/api/users/guest",
            			    "/oauth2/**", "/login/oauth2/**", "/oauth2/callback/**",
            			    "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
            			).permitAll()
                .requestMatchers("/api/users/profile").hasAnyAuthority("USER", "RENTER", "ADMIN")
                .requestMatchers("/api/users/admin/**").hasAuthority("ADMIN")
                .requestMatchers("/api/users/update/**").hasAnyAuthority("USER", "RENTER", "ADMIN")
                .anyRequest().authenticated()
            )
            .sessionManagement(management -> management.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .oauth2Login(oauth2 -> oauth2
                .successHandler(oAuth2AuthenticationSuccessHandler)
            );

        http.addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}