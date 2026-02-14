package com.juicebiz.controller.admin;

import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.entity.JuiceOrderStatus;
import com.juicebiz.repository.JuiceOrderRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/juice-orders")
public class AdminJuiceOrderController {

    private final JuiceOrderRepository juiceOrderRepository;

    public AdminJuiceOrderController(JuiceOrderRepository juiceOrderRepository) {
        this.juiceOrderRepository = juiceOrderRepository;
    }

    @GetMapping
    public List<JuiceOrder> list(@RequestParam(required = false) JuiceOrderStatus status,
                                 @RequestParam(required = false) String customerName,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                 @RequestParam(required = false) String orderNumber) {
        if (orderNumber != null && !orderNumber.isBlank()) {
            return juiceOrderRepository.findByOrderNumber(orderNumber).stream().toList();
        }
        return juiceOrderRepository.findFiltered(status, customerName, startDate, endDate);
    }

    @GetMapping("/{id}")
    public ResponseEntity<JuiceOrder> get(@PathVariable Long id) {
        return juiceOrderRepository.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        JuiceOrder order = juiceOrderRepository.findById(id).orElse(null);
        if (order == null) return ResponseEntity.notFound().build();
        JuiceOrderStatus newStatus = JuiceOrderStatus.valueOf(body.get("status"));
        if (newStatus == JuiceOrderStatus.CANCELLED) {
            return ResponseEntity.badRequest().body(Map.of("error", "Only customers can cancel orders"));
        }
        order.setStatus(newStatus);
        juiceOrderRepository.save(order);
        return ResponseEntity.ok(order);
    }
}
