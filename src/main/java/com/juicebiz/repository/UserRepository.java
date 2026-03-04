package com.juicebiz.repository;

import com.juicebiz.entity.User;
import com.juicebiz.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

/**
 * Database access for User entity. Spring Data JPA implements these methods; method names define the query (e.g. findByEmail → WHERE email = ?).
 */
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    /** Used by EmailService to get admin emails for CC on order-created and payment notifications. */
    List<User> findByRole(UserRole role);
}
