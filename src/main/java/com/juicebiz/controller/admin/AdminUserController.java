package com.juicebiz.controller.admin;

import com.juicebiz.dto.RegisterRequest;
import com.juicebiz.dto.UserProfileResponse;
import com.juicebiz.entity.User;
import com.juicebiz.entity.UserRole;
import com.juicebiz.repository.UserRepository;
import com.juicebiz.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin-only: list admins and create new admin users.
 * There is no public admin registration; only existing admins can add new admins.
 */
@RestController
@RequestMapping("/api/admin/admins")
public class AdminUserController {

    private final UserRepository userRepository;
    private final AuthService authService;

    public AdminUserController(UserRepository userRepository, AuthService authService) {
        this.userRepository = userRepository;
        this.authService = authService;
    }

    /** List all users with role ADMIN (for the admin team page). */
    @GetMapping
    public List<UserProfileResponse> listAdmins() {
        return userRepository.findByRole(UserRole.ADMIN).stream()
                .map(UserProfileResponse::from)
                .collect(Collectors.toList());
    }

    /** Create a new admin. Request body same as customer registration (email, fullName, phone, password). */
    @PostMapping
    public ResponseEntity<?> createAdmin(@Valid @RequestBody RegisterRequest req) {
        try {
            User user = authService.createAdmin(req);
            return ResponseEntity.ok(Map.of(
                    "message", "Admin added successfully",
                    "user", UserProfileResponse.from(user)
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
