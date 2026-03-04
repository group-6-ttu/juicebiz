package com.juicebiz.controller;

import com.juicebiz.dto.PaymentRequest;
import com.juicebiz.entity.Payment;
import com.juicebiz.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Payment API: record a payment and list "my payments".
 * All endpoints require a valid session. We only support orderType JUICE; the service updates order amount_paid and may set status to PARTIAL_PAID when 50%+ is paid, and sends status-based payment emails (async).
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** Record a payment for a juice order. Customer can only pay for their own order. */
    @PostMapping
    public ResponseEntity<?> makePayment(@Valid @RequestBody PaymentRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        try {
            Payment payment = paymentService.recordPayment(userId, req);
            return ResponseEntity.ok(payment);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", e.getMessage()));
        }
    }

    /** List all payments made by the logged-in customer (for "My payments" page). */
    @GetMapping("/my-payments")
    public ResponseEntity<?> myPayments(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(paymentService.findByCustomerIdAsResponse(userId));
    }
}
