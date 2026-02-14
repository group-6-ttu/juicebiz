package com.juicebiz.controller.admin;

import com.juicebiz.entity.*;
import com.juicebiz.repository.*;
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
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportsController {

    private final JuiceOrderRepository juiceOrderRepository;
    private final RentalOrderRepository rentalOrderRepository;
    private final ServiceBookingRepository serviceBookingRepository;
    private final PaymentRepository paymentRepository;

    public AdminReportsController(JuiceOrderRepository juiceOrderRepository, RentalOrderRepository rentalOrderRepository,
                                  ServiceBookingRepository serviceBookingRepository, PaymentRepository paymentRepository) {
        this.juiceOrderRepository = juiceOrderRepository;
        this.rentalOrderRepository = rentalOrderRepository;
        this.serviceBookingRepository = serviceBookingRepository;
        this.paymentRepository = paymentRepository;
    }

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

    @GetMapping("/order-status")
    public ResponseEntity<Map<String, Object>> orderStatusReport() {
        Map<String, Object> report = new HashMap<>();
        report.put("juiceOrders", juiceOrderRepository.findAllByOrderByCreatedAtDesc().stream().collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting())));
        report.put("rentalOrders", rentalOrderRepository.findAllByOrderByCreatedAtDesc().stream().collect(Collectors.groupingBy(o -> o.getStatus().name(), Collectors.counting())));
        report.put("serviceBookings", serviceBookingRepository.findAllByOrderByCreatedAtDesc().stream().collect(Collectors.groupingBy(b -> b.getStatus().name(), Collectors.counting())));
        return ResponseEntity.ok(report);
    }
}
