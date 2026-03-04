package com.juicebiz.service;

import com.juicebiz.dto.LoginRequest;
import com.juicebiz.dto.RegisterRequest;
import com.juicebiz.entity.User;
import com.juicebiz.entity.UserRole;
import com.juicebiz.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Register new customers, and verify login (email + password).
 * Passwords are hashed with BCrypt before saving so we never store plain text.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    /** Create a new user with role CUSTOMER. Throws if email already exists. Sends welcome email. */
    @Transactional
    public User register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhone().trim());
        user.setRole(UserRole.CUSTOMER);
        user.setIsActive(true);
        user = userRepository.save(user);
        emailService.sendWelcome(user.getEmail(), user.getFullName());
        return user;
    }

    /** Create a new admin user. Only callable by existing admins. Email must be unique. */
    @Transactional
    public User createAdmin(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User user = new User();
        user.setEmail(req.getEmail().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName().trim());
        user.setPhone(req.getPhone().trim());
        user.setRole(UserRole.ADMIN);
        user.setIsActive(true);
        return userRepository.save(user);
    }

    /** Find user by email and check password. Throws if wrong or account disabled. */
    public User login(LoginRequest req) {
        User user = userRepository.findByEmail(req.getEmail().trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!user.getIsActive()) {
            throw new IllegalArgumentException("Account is disabled");
        }
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return user;
    }

    public User getById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
