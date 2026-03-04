package com.juicebiz.dto;

import com.juicebiz.entity.JuiceOrder;
import com.juicebiz.entity.JuiceOrderItem;
import com.juicebiz.entity.JuiceOrderStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Safe to serialize: no lazy JPA relations. Use this for API responses to avoid
 * LazyInitializationException and ERR_INCOMPLETE_CHUNKED_ENCODING.
 */
public class JuiceOrderResponse {

    private Long id;
    private String orderNumber;
    private String customerName;
    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private JuiceOrderStatus status;
    private LocalDate deliveryDate;
    private LocalDateTime createdAt;
    private List<ItemSummary> items = new ArrayList<>();

    public static JuiceOrderResponse from(JuiceOrder order) {
        JuiceOrderResponse r = new JuiceOrderResponse();
        r.setId(order.getId());
        r.setOrderNumber(order.getOrderNumber());
        r.setCustomerName(order.getCustomer() != null ? order.getCustomer().getFullName() : null);
        r.setTotalAmount(order.getTotalAmount());
        r.setAmountPaid(order.getAmountPaid());
        r.setStatus(order.getStatus());
        r.setDeliveryDate(order.getDeliveryDate());
        r.setCreatedAt(order.getCreatedAt());
        for (JuiceOrderItem item : order.getItems()) {
            ItemSummary s = new ItemSummary();
            s.setJuiceFlavorName(item.getJuiceFlavor() != null ? item.getJuiceFlavor().getName() : null);
            s.setContainerTypeName(item.getContainerType() != null ? item.getContainerType().getName() : null);
            s.setQuantity(item.getQuantity());
            s.setUnitPrice(item.getUnitPrice());
            s.setSubtotal(item.getSubtotal());
            r.getItems().add(s);
        }
        return r;
    }

    public static class ItemSummary {
        private String juiceFlavorName;
        private String containerTypeName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
        public String getJuiceFlavorName() { return juiceFlavorName; }
        public void setJuiceFlavorName(String juiceFlavorName) { this.juiceFlavorName = juiceFlavorName; }
        public String getContainerTypeName() { return containerTypeName; }
        public void setContainerTypeName(String containerTypeName) { this.containerTypeName = containerTypeName; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer quantity) { this.quantity = quantity; }
        public BigDecimal getUnitPrice() { return unitPrice; }
        public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
        public BigDecimal getSubtotal() { return subtotal; }
        public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public JuiceOrderStatus getStatus() { return status; }
    public void setStatus(JuiceOrderStatus status) { this.status = status; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<ItemSummary> getItems() { return items; }
    public void setItems(List<ItemSummary> items) { this.items = items; }
}
