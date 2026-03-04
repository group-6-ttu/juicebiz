package com.juicebiz.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security configuration.
 * We do NOT use Spring Security's URL-based auth (e.g. form login). Instead we use our own
 * SessionFilter to check session for /api/* and admin role for /api/admin/*. This class only:
 * - Disables CSRF for our API (we use session cookies; CSRF can be added later if needed).
 * - Allows all HTTP requests through (anyRequest().permitAll()); SessionFilter does the real gate-keeping.
 * - Provides a BCrypt password encoder bean so we can hash passwords when registering and check them at login.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /** Allow all requests; our SessionFilter enforces login and admin for /api/* and /api/admin/*. */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    /** BCrypt hashes passwords so we never store plain text. Used in AuthService and DataLoader. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
