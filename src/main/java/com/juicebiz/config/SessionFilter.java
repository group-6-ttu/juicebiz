package com.juicebiz.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Runs before every request that hits /api/* (registered in WebConfig).
 * Think of it as the "bouncer" at the API door:
 * - If the path is "public" (e.g. login, register, flavors, containers), the request goes through.
 * - Otherwise we check: is there a session with userId? If not → 401 Unauthorized (not logged in).
 * - If the path is /api/admin/* we also check: is the role ADMIN? If not → 403 Forbidden.
 * Session is created in AuthController when the user logs in (userId and role stored).
 * The browser sends the session cookie (JSESSIONID) automatically on later requests.
 */
@Component
public class SessionFilter extends OncePerRequestFilter {

    /** Paths that do not require login. Guests can browse catalog; login/register for auth. */
    private static final List<String> PUBLIC_PATHS = Arrays.asList(
        "/api/auth/login",
        "/api/auth/register",
        "/api/juices/flavors",
        "/api/juices/containers",
        "/error",
        "/favicon.ico"
    );

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        // Only apply to /api/* paths; static resources and other paths skip this filter.
        if (!path.startsWith("/api/")) {
            filterChain.doFilter(request, response);
            return;
        }
        // Public paths: no session required (e.g. login, register, get flavors/containers).
        if (PUBLIC_PATHS.stream().anyMatch(path::startsWith)) {
            filterChain.doFilter(request, response);
            return;
        }
        // Require session with userId (set at login). request.getSession(false) = don't create a new session if missing.
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Not authenticated\"}");
            return;
        }
        // Admin paths: must have role ADMIN (set at login).
        if (path.startsWith("/api/admin/")) {
            String role = (String) session.getAttribute("role");
            if (role == null || !"ADMIN".equals(role)) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Admin access required\"}");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
