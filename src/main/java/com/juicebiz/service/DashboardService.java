package com.juicebiz.service;

import com.juicebiz.entity.*;
import com.juicebiz.repository.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
public class DashboardService {

    private final JuiceOrderRepository juiceOrderRepository;
    private final RentalOrderRepository rentalOrderRepository;
    private final ServiceBookingRepository serviceBookingRepository;
    private final PaymentRepository paymentRepository;

    public DashboardService(JuiceOrderRepository juiceOrderRepository, RentalOrderRepository rentalOrderRepository,
                            ServiceBookingRepository serviceBookingRepository, PaymentRepository paymentRepository) {
        this.juiceOrderRepository = juiceOrderRepository;
        this.rentalOrderRepository = rentalOrderRepository;
        this.serviceBookingRepository = serviceBookingRepository;
        this.paymentRepository = paymentRepository;
    }

    public Map<String, Object> getCustomerDashboard(Long customerId) {
        Map<String, Object> dash = new HashMap<>();
        List<JuiceOrder> juiceOrders = juiceOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        List<RentalOrder> rentalOrders = rentalOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        List<ServiceBooking> serviceBookings = serviceBookingRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);

        long pendingCount = Stream.concat(
                juiceOrders.stream().filter(o -> o.getStatus() != JuiceOrderStatus.CANCELLED && o.getStatus() != JuiceOrderStatus.DELIVERED),
                Stream.concat(
                        rentalOrders.stream().filter(o -> o.getStatus() != RentalOrderStatus.CANCELLED && o.getStatus() != RentalOrderStatus.COMPLETED),
                        serviceBookings.stream().filter(b -> b.getStatus() != ServiceBookingStatus.CANCELLED && b.getStatus() != ServiceBookingStatus.COMPLETED)
                )
        ).count();

        BigDecimal outstanding = BigDecimal.ZERO;
        for (JuiceOrder o : juiceOrders) {
            if (o.getStatus() != JuiceOrderStatus.CANCELLED && o.getStatus() != JuiceOrderStatus.DELIVERED)
                outstanding = outstanding.add(o.getTotalAmount().subtract(o.getAmountPaid()));
        }
        for (RentalOrder o : rentalOrders) {
            if (o.getStatus() != RentalOrderStatus.CANCELLED && o.getStatus() != RentalOrderStatus.COMPLETED)
                outstanding = outstanding.add(o.getTotalAmount().add(o.getPenaltyAmount() != null ? o.getPenaltyAmount() : BigDecimal.ZERO).subtract(o.getAmountPaid()));
        }
        for (ServiceBooking b : serviceBookings) {
            if (b.getStatus() != ServiceBookingStatus.CANCELLED && b.getStatus() != ServiceBookingStatus.COMPLETED)
                outstanding = outstanding.add(b.getTotalAmount().subtract(b.getAmountPaid()));
        }

        dash.put("pendingOrdersCount", pendingCount);
        dash.put("outstandingBalance", outstanding);
        dash.put("recentJuiceOrders", juiceOrders.stream().limit(5).toList());
        dash.put("recentRentalOrders", rentalOrders.stream().limit(5).toList());
        dash.put("recentServiceBookings", serviceBookings.stream().limit(5).toList());
        return dash;
    }

    public Map<String, Object> getAdminDashboard() {
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        LocalDateTime endOfToday = LocalDate.now().atTime(LocalTime.MAX);

        long juiceToday = juiceOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startOfToday) && !o.getCreatedAt().isAfter(endOfToday))
                .count();
        long rentalToday = rentalOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> !o.getCreatedAt().isBefore(startOfToday) && !o.getCreatedAt().isAfter(endOfToday))
                .count();
        long serviceToday = serviceBookingRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> !b.getCreatedAt().isBefore(startOfToday) && !b.getCreatedAt().isAfter(endOfToday))
                .count();

        BigDecimal revenueToday = paymentRepository.sumAmountBetween(startOfToday, endOfToday);
        if (revenueToday == null) revenueToday = BigDecimal.ZERO;

        long pendingPayments = juiceOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> o.getStatus() != JuiceOrderStatus.CANCELLED && o.getStatus() != JuiceOrderStatus.DELIVERED && o.getAmountPaid().compareTo(o.getTotalAmount()) < 0).count()
                + rentalOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> o.getStatus() != RentalOrderStatus.CANCELLED && o.getStatus() != RentalOrderStatus.COMPLETED && o.getAmountPaid().compareTo(o.getTotalAmount().add(o.getPenaltyAmount() != null ? o.getPenaltyAmount() : BigDecimal.ZERO)) < 0).count()
                + serviceBookingRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(b -> b.getStatus() != ServiceBookingStatus.CANCELLED && b.getStatus() != ServiceBookingStatus.COMPLETED && b.getAmountPaid().compareTo(b.getTotalAmount()) < 0).count();

        long activeRentals = rentalOrderRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(o -> o.getStatus() == RentalOrderStatus.ACTIVE).count();

        Map<String, Object> dash = new HashMap<>();
        dash.put("ordersToday", juiceToday + rentalToday + serviceToday);
        dash.put("revenueToday", revenueToday);
        dash.put("pendingPaymentsCount", pendingPayments);
        dash.put("activeRentalsCount", activeRentals);
        dash.put("recentJuiceOrders", juiceOrderRepository.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        dash.put("recentRentalOrders", rentalOrderRepository.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        dash.put("recentServiceBookings", serviceBookingRepository.findAllByOrderByCreatedAtDesc().stream().limit(5).toList());
        return dash;
    }
}
