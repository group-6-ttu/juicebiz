package com.juicebiz.service;

import com.juicebiz.dto.PaymentRequest;
import com.juicebiz.dto.PaymentResponse;
import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.entity.JuiceOrderStatus;
import com.juicebiz.entity.OrderType;
import com.juicebiz.entity.Payment;
import com.juicebiz.entity.User;
import com.juicebiz.repository.JuiceOrderRepository;
import com.juicebiz.repository.PaymentRepository;
import com.juicebiz.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles recording payments for juice orders.
 * Business rule: when the customer has paid at least 50% of the order total,
 * the order status moves from PENDING to PARTIAL_PAID.
 */
@Service
public class PaymentService {

    /** Minimum fraction of total that must be paid before we mark order as partially paid (50%). */
    private static final BigDecimal MIN_PAYMENT_PERCENT = new BigDecimal("0.50");

    private final PaymentRepository paymentRepository;
    private final JuiceOrderRepository juiceOrderRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public PaymentService(PaymentRepository paymentRepository, JuiceOrderRepository juiceOrderRepository,
                          UserRepository userRepository, EmailService emailService) {
        this.paymentRepository = paymentRepository;
        this.juiceOrderRepository = juiceOrderRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /**
     * Records a payment for a juice order. Updates the order's amount_paid and,
     * if 50% or more is now paid, sets status to PARTIAL_PAID.
     */
    @Transactional
    public Payment recordPayment(Long customerId, PaymentRequest req) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        // We only support juice orders in this simplified project
        JuiceOrder order = juiceOrderRepository.findById(req.getOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Not your order");
        }
        if (order.getStatus() == JuiceOrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Order is cancelled");
        }

        // Create payment record
        Payment payment = new Payment();
        payment.setCustomer(customer);
        payment.setOrderType(OrderType.JUICE);
        payment.setOrderId(req.getOrderId());
        payment.setAmount(req.getAmount());
        payment.setPaymentMethod(req.getPaymentMethod());
        if (req.getTransactionReference() != null) {
            payment.setTransactionReference(req.getTransactionReference());
        }

        // Update order: add this payment to amount_paid
        BigDecimal newPaid = order.getAmountPaid().add(req.getAmount());
        order.setAmountPaid(newPaid);
        // If they've paid at least 50%, move status from PENDING to PARTIAL_PAID
        boolean reachedHalfOrMore = newPaid.compareTo(order.getTotalAmount().multiply(MIN_PAYMENT_PERCENT)) >= 0;
        if (order.getStatus() == JuiceOrderStatus.PENDING && reachedHalfOrMore) {
            order.setStatus(JuiceOrderStatus.PARTIAL_PAID);
        }
        juiceOrderRepository.save(order);

        if (reachedHalfOrMore) {
            emailService.sendPaymentReceivedNotifyAdmins(order.getOrderNumber(), order.getCustomer().getFullName(), order.getStatus());
            emailService.sendPaymentReceivedNotifyCustomer(customer.getEmail(), order.getOrderNumber(), order.getStatus());
        }

        return paymentRepository.save(payment);
    }

    /** All payments made by this customer (for "My payments" page). */
    public List<Payment> findByCustomerId(Long customerId) {
        return paymentRepository.findByCustomerIdOrderByPaymentDateDesc(customerId);
    }

    /** Same as findByCustomerId but returns DTOs to avoid lazy-load during serialization. */
    @Transactional(readOnly = true)
    public List<PaymentResponse> findByCustomerIdAsResponse(Long customerId) {
        return paymentRepository.findByCustomerIdOrderByPaymentDateDesc(customerId).stream()
                .map(PaymentResponse::from)
                .collect(Collectors.toList());
    }

    /** All payments in the system (admin view). */
    public List<Payment> findAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc();
    }

    /** Admin list with optional filters; returns DTOs to avoid lazy-load during serialization. */
    @Transactional(readOnly = true)
    public List<PaymentResponse> listForAdmin(String orderType, LocalDateTime startDate, LocalDateTime endDate) {
        List<Payment> all = paymentRepository.findAllByOrderByPaymentDateDesc();
        if (orderType != null && !orderType.isBlank()) {
            all = all.stream().filter(p -> p.getOrderType().name().equalsIgnoreCase(orderType)).collect(Collectors.toList());
        }
        if (startDate != null) {
            all = all.stream().filter(p -> !p.getPaymentDate().isBefore(startDate)).collect(Collectors.toList());
        }
        if (endDate != null) {
            all = all.stream().filter(p -> !p.getPaymentDate().isAfter(endDate)).collect(Collectors.toList());
        }
        return all.stream().map(PaymentResponse::from).collect(Collectors.toList());
    }
}
