package com.juicebiz.dto;

import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/login. Validated before AuthService.login(). */
public class LoginRequest {
    @NotBlank(message = "Email is required")
    private String email;
    @NotBlank(message = "Password is required")
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
