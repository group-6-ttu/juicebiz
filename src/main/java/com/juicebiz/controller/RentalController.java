package com.juicebiz.controller;

import com.juicebiz.dto.RentalOrderRequest;
import com.juicebiz.entity.RentalOrder;
import com.juicebiz.entity.RentalProduct;
import com.juicebiz.repository.RentalProductRepository;
import com.juicebiz.service.RentalOrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalProductRepository rentalProductRepository;
    private final RentalOrderService rentalOrderService;

    public RentalController(RentalProductRepository rentalProductRepository, RentalOrderService rentalOrderService) {
        this.rentalProductRepository = rentalProductRepository;
        this.rentalOrderService = rentalOrderService;
    }

    @GetMapping
    public List<RentalProduct> getActiveProducts() {
        return rentalProductRepository.findByIsActiveTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProduct(@PathVariable Long id) {
        return rentalProductRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<?> checkAvailability(@PathVariable Long id,
                                                @RequestParam LocalDate startDate,
                                                @RequestParam LocalDate endDate) {
        int available = rentalOrderService.getAvailableQuantity(id, startDate, endDate);
        return ResponseEntity.ok(Map.of("available", available));
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@Valid @RequestBody RentalOrderRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            RentalOrder order = rentalOrderService.create(userId, req);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<?> myOrders(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(rentalOrderService.findByCustomerId(userId));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            var order = rentalOrderService.getById(id);
            if (!order.getCustomer().getId().equals(userId)) return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            RentalOrder order = rentalOrderService.cancel(id, userId);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
