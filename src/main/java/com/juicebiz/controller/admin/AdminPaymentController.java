package com.juicebiz.controller.admin;

import com.juicebiz.entity.Payment;
import com.juicebiz.repository.PaymentRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentController {

    private final PaymentRepository paymentRepository;

    public AdminPaymentController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public List<Payment> list(@RequestParam(required = false) String orderType,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
                              @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        List<Payment> all = paymentRepository.findAllByOrderByPaymentDateDesc();
        if (orderType != null && !orderType.isBlank()) {
            all = all.stream().filter(p -> p.getOrderType().name().equalsIgnoreCase(orderType)).toList();
        }
        if (startDate != null) {
            all = all.stream().filter(p -> !p.getPaymentDate().isBefore(startDate)).toList();
        }
        if (endDate != null) {
            all = all.stream().filter(p -> !p.getPaymentDate().isAfter(endDate)).toList();
        }
        return all;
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
