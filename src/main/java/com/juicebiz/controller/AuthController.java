package com.juicebiz.controller;

import com.juicebiz.dto.LoginRequest;
import com.juicebiz.dto.RegisterRequest;
import com.juicebiz.dto.UserProfileResponse;
import com.juicebiz.entity.User;
import com.juicebiz.service.AuthService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Auth API: register, login, logout, profile.
 * - Register and login are PUBLIC (no session required); SessionFilter allows /api/auth/login and /api/auth/register.
 * - After login we store userId and role in the session; the browser sends the session cookie on later requests so we know who is calling.
 * - Profile and logout require a valid session (SessionFilter checks /api/*).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** Create a new customer account. Email must be unique. */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        try {
            User user = authService.register(req);
            return ResponseEntity.ok(Map.of(
                "message", "Registration successful",
                "user", UserProfileResponse.from(user)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Check email/password; if valid, store user id and role in session and return redirect URL. */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
        try {
            User user = authService.login(req);
            // Store in session so SessionFilter and other APIs can identify this user
            session.setAttribute("userId", user.getId());
            session.setAttribute("role", user.getRole().name());
            Map<String, Object> body = new HashMap<>();
            body.put("message", "Login successful");
            body.put("user", UserProfileResponse.from(user));
            body.put("redirect", user.getRole() == com.juicebiz.entity.UserRole.ADMIN ? "/admin/dashboard.html" : "/customer/dashboard.html");
            return ResponseEntity.ok(body);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** Clear the session so the user is logged out. */
    @GetMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

    /** Return the currently logged-in user's info (requires valid session). */
    @GetMapping("/profile")
    public ResponseEntity<?> profile(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        User user = authService.getById(userId);
        return ResponseEntity.ok(UserProfileResponse.from(user));
    }
}
