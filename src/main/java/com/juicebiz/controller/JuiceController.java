package com.juicebiz.controller;

import com.juicebiz.dto.JuiceOrderRequest;
import com.juicebiz.dto.JuiceOrderResponse;
import com.juicebiz.entity.ContainerType;
import com.juicebiz.entity.JuiceFlavor;
import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.repository.ContainerTypeRepository;
import com.juicebiz.repository.JuiceFlavorRepository;
import com.juicebiz.service.JuiceOrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Customer-facing juice API: catalog, orders, cancel.
 * - GET /flavors and GET /containers are PUBLIC (SessionFilter allows them so the shop page works without login).
 * - POST/GET /orders and PUT cancel require a valid session; we use session userId to create orders and to ensure a customer only sees/cancels their own orders.
 */
@RestController
@RequestMapping("/api/juices")
public class JuiceController {

    private final JuiceFlavorRepository juiceFlavorRepository;
    private final ContainerTypeRepository containerTypeRepository;
    private final JuiceOrderService juiceOrderService;

    public JuiceController(JuiceFlavorRepository juiceFlavorRepository, ContainerTypeRepository containerTypeRepository,
                           JuiceOrderService juiceOrderService) {
        this.juiceFlavorRepository = juiceFlavorRepository;
        this.containerTypeRepository = containerTypeRepository;
        this.juiceOrderService = juiceOrderService;
    }

    /** Public: list active juice flavors for the shop. */
    @GetMapping("/flavors")
    public List<JuiceFlavor> getActiveFlavors() {
        return juiceFlavorRepository.findByIsActiveTrue();
    }

    /** Public: list active container types (size + price) for the shop. */
    @GetMapping("/containers")
    public List<ContainerType> getActiveContainers() {
        return containerTypeRepository.findByIsActiveTrue();
    }

    /** Create a juice order for the logged-in customer. Sends order-created emails (async). */
    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@Valid @RequestBody JuiceOrderRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            JuiceOrderResponse order = juiceOrderService.create(userId, req);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    /** List juice orders for the logged-in customer (most recent first). */
    @GetMapping("/orders")
    public ResponseEntity<?> myOrders(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(juiceOrderService.findByCustomerIdAsResponse(userId));
    }

    /** Get one order by id; only if it belongs to the logged-in customer (403 if not). */
    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            JuiceOrderResponse order = juiceOrderService.getByIdForCustomer(id, userId);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(e.getMessage().equals("Not authorized") ? 403 : 404).body(java.util.Map.of("error", e.getMessage()));
        }
    }

    /** Cancel order; only customer and only if status is PENDING or PARTIAL_PAID. */
    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            JuiceOrderResponse order = juiceOrderService.cancel(id, userId);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
