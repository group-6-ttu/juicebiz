package com.juicebiz.service;

import com.juicebiz.dto.JuiceOrderRequest;
import com.juicebiz.entity.*;
import com.juicebiz.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class JuiceOrderService {

    private static final BigDecimal MIN_PAYMENT_PERCENT = new BigDecimal("0.50");

    private final JuiceOrderRepository juiceOrderRepository;
    private final JuiceFlavorRepository juiceFlavorRepository;
    private final ContainerTypeRepository containerTypeRepository;
    private final UserRepository userRepository;

    public JuiceOrderService(JuiceOrderRepository juiceOrderRepository, JuiceFlavorRepository juiceFlavorRepository,
                             ContainerTypeRepository containerTypeRepository, UserRepository userRepository) {
        this.juiceOrderRepository = juiceOrderRepository;
        this.juiceFlavorRepository = juiceFlavorRepository;
        this.containerTypeRepository = containerTypeRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public JuiceOrder create(Long customerId, JuiceOrderRequest req) {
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
        return juiceOrderRepository.save(order);
    }

    public List<JuiceOrder> findByCustomerId(Long customerId) {
        return juiceOrderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public JuiceOrder getById(Long id) {
        return juiceOrderRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    public JuiceOrder getByOrderNumber(String orderNumber) {
        return juiceOrderRepository.findByOrderNumber(orderNumber).orElseThrow(() -> new IllegalArgumentException("Order not found"));
    }

    public boolean canCancel(JuiceOrder order) {
        return order.getStatus() == JuiceOrderStatus.PENDING || order.getStatus() == JuiceOrderStatus.PARTIAL_PAID;
    }

    @Transactional
    public JuiceOrder cancel(Long orderId, Long customerId) {
        JuiceOrder order = getById(orderId);
        if (!order.getCustomer().getId().equals(customerId)) {
            throw new IllegalArgumentException("Not authorized to cancel this order");
        }
        if (!canCancel(order)) {
            throw new IllegalArgumentException("Order cannot be cancelled in current status");
        }
        order.setStatus(JuiceOrderStatus.CANCELLED);
        return juiceOrderRepository.save(order);
    }

    public BigDecimal getMinimumPayment(JuiceOrder order) {
        return order.getTotalAmount().multiply(MIN_PAYMENT_PERCENT).setScale(2, RoundingMode.HALF_UP);
    }
}
