package com.juicebiz.controller.admin;

import com.juicebiz.dto.PaymentResponse;
import com.juicebiz.repository.PaymentRepository;
import com.juicebiz.service.PaymentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Admin API: list all payments (with optional filters) and revenue report for a date range. */
@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentRepository paymentRepository;
    private final PaymentService paymentService;

    public AdminPaymentController(PaymentRepository paymentRepository, PaymentService paymentService) {
        this.paymentRepository = paymentRepository;
        this.paymentService = paymentService;
    }

    /** List payments; optional query params: orderType, startDate, endDate. */
    @GetMapping
    public List<PaymentResponse> list(@RequestParam(required = false) String orderType,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return paymentService.listForAdmin(orderType, startDate, endDate);
    }

    @GetMapping("/report")
    public ResponseEntity<Map<String, Object>> report(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate start,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate end) {
        LocalDateTime startDt = start != null ? start.atStartOfDay() : LocalDateTime.now().minusDays(30);
        LocalDateTime endDt = end != null ? end.atTime(23, 59, 59) : LocalDateTime.now();
        java.math.BigDecimal total = paymentRepository.sumAmountBetween(startDt, endDt);
        if (total == null) total = java.math.BigDecimal.ZERO;
        return ResponseEntity.ok(Map.of("totalCollected", total, "startDate", startDt, "endDate", endDt));
    }
}
