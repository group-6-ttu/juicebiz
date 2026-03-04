package com.juicebiz.dto;

import com.juicebiz.entity.UserRole;
import java.time.LocalDateTime;

/** Returned by GET /api/auth/profile. Exposes user info without password. */
public class UserProfileResponse {
    private Long id;
    private String email;
    private String fullName;
    private String phone;
    private UserRole role;
    private LocalDateTime createdAt;

    public static UserProfileResponse from(com.juicebiz.entity.User u) {
        UserProfileResponse r = new UserProfileResponse();
        r.setId(u.getId());
        r.setEmail(u.getEmail());
        r.setFullName(u.getFullName());
        r.setPhone(u.getPhone());
        r.setRole(u.getRole());
        r.setCreatedAt(u.getCreatedAt());
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
