package com.juicebiz.service;

import com.juicebiz.dto.PaymentRequest;
import com.juicebiz.entity.*;
import com.juicebiz.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PaymentService {

    private static final BigDecimal MIN_PAYMENT_PERCENT = new BigDecimal("0.50");

    private final PaymentRepository paymentRepository;
    private final JuiceOrderRepository juiceOrderRepository;
    private final RentalOrderRepository rentalOrderRepository;
    private final ServiceBookingRepository serviceBookingRepository;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository, JuiceOrderRepository juiceOrderRepository,
                          RentalOrderRepository rentalOrderRepository, ServiceBookingRepository serviceBookingRepository,
                          UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.juiceOrderRepository = juiceOrderRepository;
        this.rentalOrderRepository = rentalOrderRepository;
        this.serviceBookingRepository = serviceBookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Payment recordPayment(Long customerId, PaymentRequest req) {
        User customer = userRepository.findById(customerId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        OrderType type = OrderType.valueOf(req.getOrderType().toUpperCase());
        if (req.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Payment payment = new Payment();
        payment.setCustomer(customer);
        payment.setOrderType(type);
        payment.setOrderId(req.getOrderId());
        payment.setAmount(req.getAmount());
        payment.setPaymentMethod(req.getPaymentMethod());
        if (req.getTransactionReference() != null) payment.setTransactionReference(req.getTransactionReference());

        switch (type) {
            case JUICE -> {
                JuiceOrder jo = juiceOrderRepository.findById(req.getOrderId()).orElseThrow(() -> new IllegalArgumentException("Order not found"));
                if (!jo.getCustomer().getId().equals(customerId)) throw new IllegalArgumentException("Not your order");
                if (jo.getStatus() == JuiceOrderStatus.CANCELLED) throw new IllegalArgumentException("Order is cancelled");
                BigDecimal newPaid = jo.getAmountPaid().add(req.getAmount());
                jo.setAmountPaid(newPaid);
                if (jo.getStatus() == JuiceOrderStatus.PENDING && newPaid.compareTo(jo.getTotalAmount().multiply(MIN_PAYMENT_PERCENT)) >= 0) {
                    jo.setStatus(JuiceOrderStatus.PARTIAL_PAID);
                }
                juiceOrderRepository.save(jo);
            }
            case RENTAL -> {
                RentalOrder ro = rentalOrderRepository.findById(req.getOrderId()).orElseThrow(() -> new IllegalArgumentException("Order not found"));
                if (!ro.getCustomer().getId().equals(customerId)) throw new IllegalArgumentException("Not your order");
                if (ro.getStatus() == RentalOrderStatus.CANCELLED) throw new IllegalArgumentException("Order is cancelled");
                BigDecimal newPaid = ro.getAmountPaid().add(req.getAmount());
                ro.setAmountPaid(newPaid);
                if (ro.getStatus() == RentalOrderStatus.PENDING && newPaid.compareTo(ro.getTotalAmount().multiply(MIN_PAYMENT_PERCENT)) >= 0) {
                    ro.setStatus(RentalOrderStatus.CONFIRMED);
                }
                rentalOrderRepository.save(ro);
            }
            case SERVICE -> {
                ServiceBooking sb = serviceBookingRepository.findById(req.getOrderId()).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
                if (!sb.getCustomer().getId().equals(customerId)) throw new IllegalArgumentException("Not your booking");
                if (sb.getStatus() == ServiceBookingStatus.CANCELLED) throw new IllegalArgumentException("Booking is cancelled");
                BigDecimal newPaid = sb.getAmountPaid().add(req.getAmount());
                sb.setAmountPaid(newPaid);
                if (sb.getStatus() == ServiceBookingStatus.PENDING && newPaid.compareTo(sb.getTotalAmount().multiply(MIN_PAYMENT_PERCENT)) >= 0) {
                    sb.setStatus(ServiceBookingStatus.CONFIRMED);
                }
                serviceBookingRepository.save(sb);
            }
        }

        return paymentRepository.save(payment);
    }

    public List<Payment> findByCustomerId(Long customerId) {
        return paymentRepository.findByCustomerIdOrderByPaymentDateDesc(customerId);
    }

    public List<Payment> findByOrder(OrderType orderType, Long orderId) {
        return paymentRepository.findByOrderTypeAndOrderId(orderType, orderId);
    }

    public List<Payment> findAllPayments() {
        return paymentRepository.findAllByOrderByPaymentDateDesc();
    }
}
