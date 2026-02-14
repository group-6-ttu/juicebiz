package com.juicebiz.controller.admin;

import com.juicebiz.entity.RentalDamage;
import com.juicebiz.entity.RentalOrder;
import com.juicebiz.entity.RentalOrderStatus;
import com.juicebiz.repository.RentalDamageRepository;
import com.juicebiz.repository.RentalOrderRepository;
import com.juicebiz.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/rental-orders")
public class AdminRentalOrderController {

    private final RentalOrderRepository rentalOrderRepository;
    private final RentalDamageRepository rentalDamageRepository;
    private final AuthService authService;

    public AdminRentalOrderController(RentalOrderRepository rentalOrderRepository, RentalDamageRepository rentalDamageRepository, AuthService authService) {
        this.rentalOrderRepository = rentalOrderRepository;
        this.rentalDamageRepository = rentalDamageRepository;
        this.authService = authService;
    }

    @GetMapping
    public List<RentalOrder> list() {
        return rentalOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalOrder> get(@PathVariable Long id) {
        return rentalOrderRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        RentalOrder order = rentalOrderRepository.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        RentalOrderStatus newStatus = RentalOrderStatus.valueOf(body.get("status"));
        if (newStatus == RentalOrderStatus.CANCELLED) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only customers can cancel orders"));
        }
        order.setStatus(newStatus);
        rentalOrderRepository.save(order);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/{id}/damages")
    public List<RentalDamage> getDamages(@PathVariable Long id) {
        return rentalDamageRepository.findByRentalOrderIdOrderByRecordedAtDesc(id);
    }

    @PostMapping("/{id}/damages")
    public ResponseEntity<?> recordDamage(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session) {
        RentalOrder order = rentalOrderRepository.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        Long adminId = (Long) session.getAttribute("userId");
        RentalDamage d = new RentalDamage();
        d.setRentalOrder(order);
        d.setDescription((String) body.get("description"));
        d.setPenaltyAmount(new BigDecimal(body.get("penaltyAmount").toString()));
        d.setRecordedBy(authService.getById(adminId));
        rentalDamageRepository.save(d);
        order.setPenaltyAmount(order.getPenaltyAmount() != null ? order.getPenaltyAmount().add(d.getPenaltyAmount()) : d.getPenaltyAmount());
        rentalOrderRepository.save(order);
        return ResponseEntity.ok(d);
    }
}
