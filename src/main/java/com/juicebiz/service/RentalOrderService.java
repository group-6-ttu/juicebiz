package com.juicebiz.service;

import com.juicebiz.dto.RentalOrderRequest;
import com.juicebiz.entity.RentalOrder;
import com.juicebiz.entity.RentalOrderStatus;
import com.juicebiz.entity.RentalProduct;
import com.juicebiz.entity.User;
import com.juicebiz.repository.RentalOrderRepository;
import com.juicebiz.repository.RentalProductRepository;
import com.juicebiz.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalOrderService {

    private static final BigDecimal MIN_PAYMENT_PERCENT = new BigDecimal("0.50");

    private final RentalOrderRepository rentalOrderRepository;
    private final RentalProductRepository rentalProductRepository;
    private final UserRepository userRepository;

    public RentalOrderService(RentalOrderRepository rentalOrderRepository, RentalProductRepository rentalProductRepository,
                             UserRepository userRepository) {
        this.rentalOrderRepository = rentalOrderRepository;
        this.rentalProductRepository = rentalProductRepository;
        this.userRepository = userRepository;
    }

    public int getAvailableQuantity(Long productId, java.time.LocalDate startDate, java.time.LocalDate endDate) {
        RentalProduct product = rentalProductRepository.findById(productId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        List<RentalOrder> overlapping = rentalOrderRepository.findOverlappingOrders(productId, startDate, endDate,
                List.of(RentalOrderStatus.CONFIRMED, RentalOrderStatus.ACTIVE));
        int rented = overlapping.stream().mapToInt(RentalOrder::getQuantity).sum();
        return Math.max(0, product.getQuantityAvailable() - rented);
    }

    @Transactional
    public RentalOrder create(Long customerId, RentalOrderRequest req) {
        User customer = userRepository.findById(customerId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }
        RentalProduct product = rentalProductRepository.findById(req.getRentalProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (!product.getIsActive()) throw new IllegalArgumentException("Product is not available");
        int available = getAvailableQuantity(product.getId(), req.getStartDate(), req.getEndDate());
        if (req.getQuantity() > available) {
            throw new IllegalArgumentException("Insufficient quantity available. Available: " + available);
        }

        long days = ChronoUnit.DAYS.between(req.getStartDate(), req.getEndDate()) + 1;
        if (days <= 0) throw new IllegalArgumentException("Invalid date range");
        BigDecimal total = product.getDailyRate().multiply(BigDecimal.valueOf(req.getQuantity() * days)).setScale(2, RoundingMode.HALF_UP);

        RentalOrder order = new RentalOrder();
        order.setOrderNumber("RO" + System.currentTimeMillis());
        order.setCustomer(customer);
        order.setRentalProduct(product);
        order.setQuantity(req.getQuantity());
        order.setStartDate(req.getStartDate());
        order.setEndDate(req.getEndDate());
        order.setDailyRate(product.getDailyRate());
        order.setTotalAmount(total);
        order.setAmountPaid(BigDecimal.ZERO);
        order.setPenaltyAmount(BigDecimal.ZERO);
        order.setStatus(RentalOrderStatus.PENDING);
        return rentalOrderRepository.save(order);
    }

    public List<RentalOrder> findByCustomerId(Long customerId) {
        return rentalOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public RentalOrder getById(Long id) {
        return rentalOrderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Rental order not found"));
    }

    public boolean canCancel(RentalOrder order) {
        return order.getStatus() == RentalOrderStatus.PENDING || order.getStatus() == RentalOrderStatus.CONFIRMED;
    }

    @Transactional
    public RentalOrder cancel(Long orderId, Long customerId) {
        RentalOrder order = getById(orderId);
        if (!order.getCustomer().getId().equals(customerId)) throw new IllegalArgumentException("Not authorized");
        if (!canCancel(order)) throw new IllegalArgumentException("Order cannot be cancelled in current status");
        order.setStatus(RentalOrderStatus.CANCELLED);
        return rentalOrderRepository.save(order);
    }

    public BigDecimal getMinimumPayment(RentalOrder order) {
        return order.getTotalAmount().multiply(MIN_PAYMENT_PERCENT).setScale(2, RoundingMode.HALF_UP);
    }
}
