package com.juicebiz.service;

import com.juicebiz.dto.JuiceOrderResponse;
import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.entity.JuiceOrderStatus;
import com.juicebiz.repository.JuiceOrderRepository;
import com.juicebiz.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Builds dashboard data for customer and admin.
 * Customer: pending order count, outstanding balance, recent juice orders.
 * Admin: orders today, revenue today, pending payments count, recent juice orders.
 */
@Service
public class DashboardService {

    private final JuiceOrderRepository juiceOrderRepository;
    private final PaymentRepository paymentRepository;

    public DashboardService(JuiceOrderRepository juiceOrderRepository, PaymentRepository paymentRepository) {
        this.juiceOrderRepository = juiceOrderRepository;
        this.paymentRepository = paymentRepository;
    }

    /**
     * Data for the customer dashboard: how many orders are still "active",
     * total balance they still owe, and last 5 juice orders.
     * Transactional so DTO conversion can load lazy relations.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getCustomerDashboard(Long customerId) {
        List<JuiceOrder> orders = juiceOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);

        // Count orders that are not yet finished (not cancelled, not delivered)
        long pendingCount = orders.stream()
                .filter(o -> o.getStatus() != JuiceOrderStatus.CANCELLED && o.getStatus() != JuiceOrderStatus.DELIVERED)
                .count();

        // Sum of (total - paid) for those same orders
        BigDecimal outstanding = BigDecimal.ZERO;
        for (JuiceOrder o : orders) {
            if (o.getStatus() != JuiceOrderStatus.CANCELLED && o.getStatus() != JuiceOrderStatus.DELIVERED) {
                outstanding = outstanding.add(o.getTotalAmount().subtract(o.getAmountPaid()));
            }
        }

        List<JuiceOrderResponse> recentDtos = orders.stream().limit(5).map(JuiceOrderResponse::from).collect(Collectors.toList());
        Map<String, Object> dash = new HashMap<>();
        dash.put("pendingOrdersCount", pendingCount);
        dash.put("outstandingBalance", outstanding);
        dash.put("recentJuiceOrders", recentDtos);
        return dash;
    }

    /**
     * Data for the admin dashboard: orders created today, revenue today,
     * how many orders still have unpaid balance, and last 5 juice orders.
     * Transactional so DTO conversion can load lazy relations.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAdminDashboard() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime endOfToday = LocalDate.now().atTime(LocalTime.MAX);

        List<JuiceOrder> allOrders = juiceOrderRepository.findAllByOrderByCreatedAtDesc();

        // Orders created today
        long ordersToday = allOrders.stream()
                .filter(o -> !o.getCreatedAt().isBefore(startOfToday) && !o.getCreatedAt().isAfter(endOfToday))
                .count();

        // Total payment amount received today
        BigDecimal revenueToday = paymentRepository.sumAmountBetween(startOfToday, endOfToday);
        if (revenueToday == null) revenueToday = BigDecimal.ZERO;

        // Orders that are not cancelled/delivered and still have balance due
        long pendingPaymentsCount = allOrders.stream()
                .filter(o -> o.getStatus() != JuiceOrderStatus.CANCELLED && o.getStatus() != JuiceOrderStatus.DELIVERED
                        && o.getAmountPaid().compareTo(o.getTotalAmount()) < 0)
                .count();

        List<JuiceOrderResponse> recentDtos = allOrders.stream().limit(5).map(JuiceOrderResponse::from).collect(Collectors.toList());
        Map<String, Object> dash = new HashMap<>();
        dash.put("ordersToday", ordersToday);
        dash.put("revenueToday", revenueToday);
        dash.put("pendingPaymentsCount", pendingPaymentsCount);
        dash.put("recentJuiceOrders", recentDtos);
        return dash;
    }
}
