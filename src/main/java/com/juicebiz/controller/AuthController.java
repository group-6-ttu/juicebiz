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

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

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

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req, HttpSession session) {
        try {
            User user = authService.login(req);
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

    @GetMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out"));
    }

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
