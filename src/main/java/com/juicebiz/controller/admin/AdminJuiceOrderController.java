package com.juicebiz.controller.admin;

import com.juicebiz.dto.JuiceOrderResponse;
import com.juicebiz.entity.JuiceOrderStatus;
import com.juicebiz.service.JuiceOrderService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Admin API for juice orders: list (with optional filters), get one, update status.
 * SessionFilter ensures only users with role ADMIN can call /api/admin/*. Status updates trigger customer emails (async).
 */
@RestController
@RequestMapping("/api/admin/juice-orders")
public class AdminJuiceOrderController {

    private final JuiceOrderService juiceOrderService;

    public AdminJuiceOrderController(JuiceOrderService juiceOrderService) {
        this.juiceOrderService = juiceOrderService;
    }

    /** List orders with optional filters: status, customer name, date range, order number. */
    @GetMapping
    public List<JuiceOrderResponse> list(@RequestParam(required = false) JuiceOrderStatus status,
                                         @RequestParam(required = false) String customerName,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                         @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
                                         @RequestParam(required = false) String orderNumber) {
        return juiceOrderService.findFilteredForAdmin(status, customerName, startDate, endDate, orderNumber);
    }

    /** Get one order by id. */
    @GetMapping("/{id}")
    public ResponseEntity<JuiceOrderResponse> get(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(juiceOrderService.getByIdAsResponse(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /** Update order status. Body: { "status": "IN_PRODUCTION" | "READY" | "DELIVERED" }. Business rules in JuiceOrderService (e.g. 50% paid before IN_PRODUCTION, full pay before DELIVERED). */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        try {
            JuiceOrderStatus newStatus = JuiceOrderStatus.valueOf(body.get("status"));
            JuiceOrderResponse order = juiceOrderService.updateStatusForAdmin(id, newStatus);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
