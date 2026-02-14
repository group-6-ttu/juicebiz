package com.juicebiz.controller;

import com.juicebiz.dto.JuiceOrderRequest;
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
import java.util.stream.Collectors;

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

    @GetMapping("/flavors")
    public List<JuiceFlavor> getActiveFlavors() {
        return juiceFlavorRepository.findByIsActiveTrue();
    }

    @GetMapping("/containers")
    public List<ContainerType> getActiveContainers() {
        return containerTypeRepository.findByIsActiveTrue();
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@Valid @RequestBody JuiceOrderRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            JuiceOrder order = juiceOrderService.create(userId, req);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<?> myOrders(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(juiceOrderService.findByCustomerId(userId));
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            JuiceOrder order = juiceOrderService.getById(id);
            if (!order.getCustomer().getId().equals(userId)) {
                return ResponseEntity.status(403).body(java.util.Map.of("error", "Not authorized"));
            }
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(java.util.Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/orders/{id}/cancel")
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            JuiceOrder order = juiceOrderService.cancel(id, userId);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }
}
