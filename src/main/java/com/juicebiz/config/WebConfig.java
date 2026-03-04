package com.juicebiz.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.List;

/**
 * Registers filters that run before controllers.
 * - CORS (order 0): Allows the frontend (e.g. http://localhost:8080) to call our API and send cookies.
 *   Without this, the browser would block requests from a different "origin" (same-origin policy).
 * - SessionFilter (order 1): Runs for every /api/* request; checks session and admin role (see SessionFilter class).
 */
@Configuration
public class WebConfig {

    /** SessionFilter runs only for /api/* so we don't touch static files or non-API paths. */
    @Bean
    public FilterRegistrationBean<SessionFilter> sessionFilterRegistration(SessionFilter filter) {
        FilterRegistrationBean<SessionFilter> reg = new FilterRegistrationBean<>(filter);
        reg.addUrlPatterns("/api/*");
        reg.setOrder(1);
        return reg;
    }

    /** CORS: allow credentials (cookies) and our frontend origins so the browser can call the API. */
    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOrigins(List.of("http://localhost:8080", "http://127.0.0.1:8080"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        FilterRegistrationBean<CorsFilter> reg = new FilterRegistrationBean<>(new CorsFilter(source));
        reg.setOrder(0);
        return reg;
    }
}
