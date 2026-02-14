package com.juicebiz.config;

import com.juicebiz.entity.*;
import com.juicebiz.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
public class DataLoader {

    @Bean
    public CommandLineRunner loadData(UserRepository userRepo, JuiceFlavorRepository flavorRepo,
                                      ContainerTypeRepository containerRepo, RentalProductRepository rentalRepo,
                                      ServiceRepository serviceRepo, ServiceCalendarRepository calendarRepo,
                                      PasswordEncoder encoder) {
        return args -> {
            if (userRepo.count() > 0) return; // already seeded
            User admin = new User();
            admin.setEmail("admin@juicebiz.com");
            admin.setPassword(encoder.encode("admin123"));
            admin.setFullName("Admin User");
            admin.setPhone("0244123456");
            admin.setRole(UserRole.ADMIN);
            admin.setIsActive(true);
            userRepo.save(admin);
            User customer = new User();
            customer.setEmail("customer@test.com");
            customer.setPassword(encoder.encode("test123"));
            customer.setFullName("Test Customer");
            customer.setPhone("0244765432");
            customer.setRole(UserRole.CUSTOMER);
            customer.setIsActive(true);
            userRepo.save(customer);

            if (flavorRepo.count() == 0) {
                for (String name : List.of("Mango", "Orange", "Pineapple", "Mixed Fruit", "Apple", "Watermelon")) {
                    JuiceFlavor f = new JuiceFlavor();
                    f.setName(name);
                    f.setIsActive(true);
                    flavorRepo.save(f);
                }
            }
            if (containerRepo.count() == 0) {
                containerRepo.save(createContainer("Pouch", 250, "3.00"));
                containerRepo.save(createContainer("Small Bottle", 350, "5.00"));
                containerRepo.save(createContainer("Medium Bottle", 500, "7.50"));
                containerRepo.save(createContainer("Large Bottle", 1000, "12.00"));
            }
            if (rentalRepo.count() == 0) {
                rentalRepo.save(createRental("Artificial Grass 10x10ft", "Event grass 10x10ft", "50", 10));
                rentalRepo.save(createRental("Artificial Grass 20x20ft", "Event grass 20x20ft", "80", 5));
                rentalRepo.save(createRental("Folding Chairs (pack of 10)", "Pack of 10 chairs", "30", 20));
                rentalRepo.save(createRental("Tables (6-seater)", "6-seater table", "40", 15));
                rentalRepo.save(createRental("Canopy Tent", "Outdoor canopy", "100", 8));
            }
            if (serviceRepo.count() == 0) {
                serviceRepo.save(createService("Juice Stand Setup", "Full juice stand", "200"));
                serviceRepo.save(createService("Event Decoration", "Event decoration", "300"));
                serviceRepo.save(createService("Buffet Service", "Buffet catering", "500"));
                serviceRepo.save(createService("Full Event Package", "Complete package", "900"));
                for (Service s : serviceRepo.findAll()) {
                    for (int i = 1; i <= 30; i++) {
                        ServiceCalendar cal = new ServiceCalendar();
                        cal.setService(s);
                        cal.setAvailableDate(LocalDate.now().plusDays(i));
                        cal.setIsBooked(false);
                        calendarRepo.save(cal);
                    }
                }
            }
        };
    }

    private ContainerType createContainer(String name, int ml, String price) {
        ContainerType c = new ContainerType();
        c.setName(name);
        c.setCapacityMl(ml);
        c.setPrice(new BigDecimal(price));
        c.setIsActive(true);
        return c;
    }

    private RentalProduct createRental(String name, String desc, String rate, int qty) {
        RentalProduct p = new RentalProduct();
        p.setName(name);
        p.setDescription(desc);
        p.setDailyRate(new BigDecimal(rate));
        p.setQuantityTotal(qty);
        p.setQuantityAvailable(qty);
        p.setIsActive(true);
        return p;
    }

    private Service createService(String name, String desc, String price) {
        Service s = new Service();
        s.setName(name);
        s.setDescription(desc);
        s.setBasePrice(new BigDecimal(price));
        s.setIsActive(true);
        return s;
    }
}
