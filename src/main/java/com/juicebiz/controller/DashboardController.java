package com.juicebiz.controller;

import com.juicebiz.service.DashboardService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Customer dashboard API: summary data (pending order count, outstanding balance, recent orders).
 * Requires valid session. Admin dashboard is under /api/admin/ (AdminDashboardController).
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /** Returns pendingOrdersCount, outstandingBalance, recentJuiceOrders for the logged-in customer. */
    @GetMapping("/customer")
    public ResponseEntity<Map<String, Object>> customerDashboard(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return ResponseEntity.status(401).build();
        return ResponseEntity.ok(dashboardService.getCustomerDashboard(userId));
    }
}
