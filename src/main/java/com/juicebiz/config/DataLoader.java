package com.juicebiz.config;

import com.juicebiz.entity.ContainerType;
import com.juicebiz.entity.JuiceFlavor;
import com.juicebiz.entity.User;
import com.juicebiz.entity.UserRole;
import com.juicebiz.repository.ContainerTypeRepository;
import com.juicebiz.repository.JuiceFlavorRepository;
import com.juicebiz.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seed data: runs once when the application starts (CommandLineRunner).
 * If the database has no users yet (first run), it creates:
 * - One admin user (admin@juicebiz.com / admin123) and one customer (customer@test.com / test123)
 *   so the team can log in and test without creating accounts manually.
 * - Sample juice flavors (Mango, Orange, Pineapple, etc.) and container types (Pouch, Small Bottle, etc.)
 *   so the shop has something to display.
 * Passwords are hashed with the same BCrypt encoder used at registration.
 */
@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner loadData(UserRepository userRepo, JuiceFlavorRepository flavorRepo,
                                      ContainerTypeRepository containerRepo, PasswordEncoder encoder) {
        return args -> {
            // Only seed if no users exist yet (avoids overwriting data on later restarts).
            if (userRepo.count() > 0) return;

            // ---- Admin user (for managing orders and catalog in admin panel) ----
            User admin = new User();
            admin.setEmail("admin@juicebiz.com");
            admin.setPassword(encoder.encode("admin123"));
            admin.setFullName("Admin User");
            admin.setPhone("0244123456");
            admin.setRole(UserRole.ADMIN);
            admin.setIsActive(true);
            userRepo.save(admin);

            // ---- Customer user (for placing orders and paying) ----
            User customer = new User();
            customer.setEmail("customer@test.com");
            customer.setPassword(encoder.encode("test123"));
            customer.setFullName("Test Customer");
            customer.setPhone("0244765432");
            customer.setRole(UserRole.CUSTOMER);
            customer.setIsActive(true);
            userRepo.save(customer);

            // ---- Juice flavors (what the customer can choose in the shop; only active ones are shown) ----
            if (flavorRepo.count() == 0) {
                for (String name : List.of("Mango", "Orange", "Pineapple", "Mixed Fruit", "Apple", "Watermelon")) {
                    JuiceFlavor f = new JuiceFlavor();
                    f.setName(name);
                    f.setIsActive(true);
                    flavorRepo.save(f);
                }
            }

            // ---- Container types (size + price per unit; e.g. Pouch 250ml = GHS 3; flavor doesn't change price) ----
            if (containerRepo.count() == 0) {
                containerRepo.save(createContainer("Pouch", 250, "3.00"));
                containerRepo.save(createContainer("Small Bottle", 350, "5.00"));
                containerRepo.save(createContainer("Medium Bottle", 500, "7.50"));
                containerRepo.save(createContainer("Large Bottle", 1000, "12.00"));
            }
        };
    }

    private ContainerType createContainer(String name, int capacityMl, String price) {
        ContainerType c = new ContainerType();
        c.setName(name);
        c.setCapacityMl(capacityMl);
        c.setPrice(new BigDecimal(price));
        c.setIsActive(true);
        return c;
    }
}
