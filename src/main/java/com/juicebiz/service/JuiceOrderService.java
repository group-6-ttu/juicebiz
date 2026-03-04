package com.juicebiz.service;

import com.juicebiz.dto.JuiceOrderRequest;
import com.juicebiz.dto.JuiceOrderResponse;
import com.juicebiz.entity.*;
import com.juicebiz.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Create juice orders, list them by customer, and cancel (only if PENDING or PARTIAL_PAID).
 * Each order has one or more "line items": flavor + container type + quantity. Total = sum of (container price × quantity).
 */
@Service
public class JuiceOrderService {

    private static final BigDecimal MIN_PAYMENT_PERCENT = new BigDecimal("0.50");

    private final JuiceOrderRepository juiceOrderRepository;
    private final JuiceFlavorRepository juiceFlavorRepository;
    private final ContainerTypeRepository containerTypeRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public JuiceOrderService(JuiceOrderRepository juiceOrderRepository, JuiceFlavorRepository juiceFlavorRepository,
                             ContainerTypeRepository containerTypeRepository, UserRepository userRepository,
                             EmailService emailService) {
        this.juiceOrderRepository = juiceOrderRepository;
        this.juiceFlavorRepository = juiceFlavorRepository;
        this.containerTypeRepository = containerTypeRepository;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }

    /** Build a new juice order from the request: validate each item (flavor, container, qty), compute total, save. Returns a DTO to avoid lazy-load issues during JSON serialization. */
    @Transactional
    public JuiceOrderResponse create(Long customerId, JuiceOrderRequest req) {
        User customer = userRepository.findById(customerId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (req.getItems() == null || req.getItems().isEmpty()) {
            throw new IllegalArgumentException("At least one order item is required");
        }
        JuiceOrder order = new JuiceOrder();
        order.setOrderNumber("JO" + System.currentTimeMillis());
        order.setCustomer(customer);
        order.setDeliveryDate(req.getDeliveryDate());
        order.setStatus(JuiceOrderStatus.PENDING);
        order.setAmountPaid(BigDecimal.ZERO);

        BigDecimal total = BigDecimal.ZERO;
        for (var itemReq : req.getItems()) {
            JuiceFlavor flavor = juiceFlavorRepository.findById(itemReq.getJuiceFlavorId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid juice flavor"));
            if (!flavor.getIsActive()) throw new IllegalArgumentException("Juice flavor is not available");
            ContainerType container = containerTypeRepository.findById(itemReq.getContainerTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("Invalid container type"));
            if (!container.getIsActive()) throw new IllegalArgumentException("Container type is not available");
            if (itemReq.getQuantity() == null || itemReq.getQuantity() < 1) throw new IllegalArgumentException("Invalid quantity");

            BigDecimal unitPrice = container.getPrice();
            BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(itemReq.getQuantity())).setScale(2, RoundingMode.HALF_UP);
            total = total.add(subtotal);

            JuiceOrderItem item = new JuiceOrderItem();
            item.setJuiceOrder(order);
            item.setJuiceFlavor(flavor);
            item.setContainerType(container);
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPrice(unitPrice);
            item.setSubtotal(subtotal);
            order.getItems().add(item);
        }
        order.setTotalAmount(total);
        JuiceOrder saved = juiceOrderRepository.save(order);
        String deliveryStr = saved.getDeliveryDate() != null ? saved.getDeliveryDate().toString() : "";
        emailService.sendOrderCreatedPayHalf(customer.getEmail(), saved.getOrderNumber(), saved.getTotalAmount(), deliveryStr);
        emailService.sendOrderCreatedNotifyAdmins(saved.getOrderNumber(), customer.getFullName(), customer.getEmail(), saved.getTotalAmount(), deliveryStr);
        return JuiceOrderResponse.from(saved);
    }

    public List<JuiceOrder> findByCustomerId(Long customerId) {
        return juiceOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    /** Same as findByCustomerId but returns DTOs to avoid lazy-load during JSON serialization. */
    @Transactional(readOnly = true)
    public List<JuiceOrderResponse> findByCustomerIdAsResponse(Long customerId) {
        return juiceOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream()
                .map(JuiceOrderResponse::from)
                .collect(Collectors.toList());
    }

    public JuiceOrder getById(Long id) {
        return juiceOrderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    /** Same as getById but returns a DTO so the API response does not trigger lazy-load. */
    @Transactional(readOnly = true)
    public JuiceOrderResponse getByIdAsResponse(Long id) {
        JuiceOrder order = juiceOrderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return JuiceOrderResponse.from(order);
    }

    /** Returns order as DTO only if it belongs to the given customer; otherwise throws. */
    @Transactional(readOnly = true)
    public JuiceOrderResponse getByIdForCustomer(Long orderId, Long customerId) {
        JuiceOrder order = juiceOrderRepository.findById(orderId).orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Not authorized");
        }
        return JuiceOrderResponse.from(order);
    }

    public JuiceOrder getByOrderNumber(String orderNumber) {
        return juiceOrderRepository.findByOrderNumber(orderNumber).orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    public boolean canCancel(JuiceOrder order) {
        return order.getStatus() == JuiceOrderStatus.PENDING || order.getStatus() == JuiceOrderStatus.PARTIAL_PAID;
    }

    @Transactional
    public JuiceOrderResponse cancel(Long orderId, Long customerId) {
        JuiceOrder order = getById(orderId);
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Not authorized to cancel this order");
        }
        if (!canCancel(order)) {
            throw new IllegalArgumentException("Order cannot be cancelled in current status");
        }
        order.setStatus(JuiceOrderStatus.CANCELLED);
        JuiceOrder saved = juiceOrderRepository.save(order);
        return JuiceOrderResponse.from(saved);
    }

    public BigDecimal getMinimumPayment(JuiceOrder order) {
        return order.getTotalAmount().multiply(MIN_PAYMENT_PERCENT).setScale(2, RoundingMode.HALF_UP);
    }

    /** Admin list with optional filters; returns DTOs to avoid lazy-load during serialization. */
    @Transactional(readOnly = true)
    public List<JuiceOrderResponse> findFilteredForAdmin(JuiceOrderStatus status, String customerName,
                                                          LocalDateTime startDate, LocalDateTime endDate, String orderNumber) {
        if (orderNumber != null && !orderNumber.isBlank()) {
            return juiceOrderRepository.findByOrderNumber(orderNumber)
                    .map(JuiceOrderResponse::from)
                    .map(Collections::singletonList)
                    .orElse(Collections.emptyList());
        }
        return juiceOrderRepository.findFiltered(status, customerName, startDate, endDate).stream()
                .map(JuiceOrderResponse::from)
                .collect(Collectors.toList());
    }

    /** Admin: update order status; returns DTO. Validates business rules before updating. */
    @Transactional
    public JuiceOrderResponse updateStatusForAdmin(Long orderId, JuiceOrderStatus newStatus) {
        JuiceOrder order = juiceOrderRepository.findById(orderId).orElseThrow(() -> new IllegalArgumentException("Order not found"));
        if (newStatus == JuiceOrderStatus.CANCELLED) {
            throw new IllegalArgumentException("Only customers can cancel orders");
        }
        // Cannot start work until at least 50% is paid
        if ((newStatus == JuiceOrderStatus.IN_PRODUCTION || newStatus == JuiceOrderStatus.READY) && order.getStatus() == JuiceOrderStatus.PENDING) {
            throw new IllegalArgumentException("Cannot start work until customer has made at least 50% payment");
        }
        // Cannot deliver until fully paid
        if (newStatus == JuiceOrderStatus.DELIVERED && order.getAmountPaid().compareTo(order.getTotalAmount()) < 0) {
            throw new IllegalArgumentException("Order must be fully paid before marking as delivered");
        }
        order.setStatus(newStatus);
        JuiceOrder saved = juiceOrderRepository.save(order);
        String customerEmail = saved.getCustomer().getEmail();
        String orderNumber = saved.getOrderNumber();
        if (newStatus == JuiceOrderStatus.IN_PRODUCTION) {
            emailService.sendStatusInProduction(customerEmail, orderNumber);
        } else if (newStatus == JuiceOrderStatus.READY) {
            boolean paidInFull = saved.getAmountPaid().compareTo(saved.getTotalAmount()) >= 0;
            emailService.sendStatusReady(customerEmail, orderNumber, paidInFull);
        } else if (newStatus == JuiceOrderStatus.DELIVERED) {
            emailService.sendStatusDelivered(customerEmail, orderNumber);
        }
        return JuiceOrderResponse.from(saved);
    }
}
