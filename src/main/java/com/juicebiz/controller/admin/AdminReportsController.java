package com.juicebiz.controller.admin;

import com.juicebiz.repository.JuiceOrderRepository;
import com.juicebiz.repository.PaymentRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Admin reports: sales (total revenue in date range) and order counts by status (PENDING, DELIVERED, etc.).
 */
@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportsController {

    private final JuiceOrderRepository juiceOrderRepository;
    private final PaymentRepository paymentRepository;

    public AdminReportsController(JuiceOrderRepository juiceOrderRepository, PaymentRepository paymentRepository) {
        this.juiceOrderRepository = juiceOrderRepository;
        this.paymentRepository = paymentRepository;
    }

    /** Total revenue (sum of all payments) between start and end date. */
    @GetMapping("/sales")
    public ResponseEntity<Map<String, Object>> salesReport(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        LocalDateTime startDt = start != null ? start.atStartOfDay() : LocalDateTime.now().minusDays(30);
        LocalDateTime endDt = end != null ? end.atTime(LocalTime.MAX) : LocalDateTime.now();
        BigDecimal total = paymentRepository.sumAmountBetween(startDt, endDt);
        if (total == null) total = BigDecimal.ZERO;
        Map<String, Object> report = new HashMap<>();
        report.put("totalRevenue", total);
        report.put("startDate", startDt);
        report.put("endDate", endDt);
        return ResponseEntity.ok(report);
    }

    /** Count of juice orders grouped by status (e.g. PENDING: 5, DELIVERED: 10). */
    @GetMapping("/order-status")
    public ResponseEntity<Map<String, Object>> orderStatusReport() {
        Map<String, Long> juiceByStatus = juiceOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting()));
        Map<String, Object> report = new HashMap<>();
        report.put("juiceOrders", juiceByStatus);
        return ResponseEntity.ok(report);
    }
}
