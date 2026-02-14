package com.juicebiz.controller;

import com.juicebiz.dto.ServiceBookingRequest;
import com.juicebiz.entity.Service;
import com.juicebiz.entity.ServiceBooking;
import com.juicebiz.entity.ServiceCalendar;
import com.juicebiz.repository.ServiceRepository;
import com.juicebiz.service.ServiceBookingService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceRepository serviceRepository;
    private final ServiceBookingService serviceBookingService;

    public ServiceController(ServiceRepository serviceRepository, ServiceBookingService serviceBookingService) {
        this.serviceRepository = serviceRepository;
        this.serviceBookingService = serviceBookingService;
    }

    @GetMapping
    public List<Service> getActiveServices() {
        return serviceRepository.findByIsActiveTrue();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getService(@PathVariable Long id) {
        return serviceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/available-dates")
    public List<ServiceCalendar> getAvailableDates(@PathVariable Long id, @RequestParam(required = false) LocalDate from) {
        return serviceBookingService.getAvailableDates(id, from);
    }

    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@Valid @RequestBody ServiceBookingRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            ServiceBooking booking = serviceBookingService.create(userId, req);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> myBookings(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(serviceBookingService.findByCustomerId(userId));
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            var booking = serviceBookingService.getById(id);
            if (!booking.getCustomer().getId().equals(userId)) return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            ServiceBooking booking = serviceBookingService.cancel(id, userId);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
