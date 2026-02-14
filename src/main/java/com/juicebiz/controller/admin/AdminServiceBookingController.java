package com.juicebiz.controller.admin;

import com.juicebiz.entity.ServiceBooking;
import com.juicebiz.entity.ServiceBookingStatus;
import com.juicebiz.repository.ServiceBookingRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/service-bookings")
public class AdminServiceBookingController {

    private final ServiceBookingRepository serviceBookingRepository;

    public AdminServiceBookingController(ServiceBookingRepository serviceBookingRepository) {
        this.serviceBookingRepository = serviceBookingRepository;
    }

    @GetMapping
    public List<ServiceBooking> list() {
        return serviceBookingRepository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceBooking> get(@PathVariable Long id) {
        return serviceBookingRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        ServiceBooking booking = serviceBookingRepository.findById(id).orElse(null);
        if (booking == null) return ResponseEntity.notFound().build();
        ServiceBookingStatus newStatus = ServiceBookingStatus.valueOf(body.get("status"));
        if (newStatus == ServiceBookingStatus.CANCELLED) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only customers can cancel bookings"));
        }
        booking.setStatus(newStatus);
        serviceBookingRepository.save(booking);
        return ResponseEntity.ok(booking);
    }
}
