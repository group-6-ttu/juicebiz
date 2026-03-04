package com.juicebiz.dto;

import com.juicebiz.entity.Payment;
import com.juicebiz.entity.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Safe to serialize: no lazy JPA relations. Use for API responses.
 */
public class PaymentResponse {

    private Long id;
    private OrderType orderType;
    private Long orderId;
    private BigDecimal amount;
    private String paymentMethod;
    private LocalDateTime paymentDate;
    private String transactionReference;
    private String customerName;

    public static PaymentResponse from(Payment p) {
        PaymentResponse r = new PaymentResponse();
        r.setId(p.getId());
        r.setOrderType(p.getOrderType());
        r.setOrderId(p.getOrderId());
        r.setAmount(p.getAmount());
        r.setPaymentMethod(p.getPaymentMethod());
        r.setPaymentDate(p.getPaymentDate());
        r.setTransactionReference(p.getTransactionReference());
        r.setCustomerName(p.getCustomer() != null ? p.getCustomer().getFullName() : null);
        return r;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OrderType getOrderType() { return orderType; }
    public void setOrderType(OrderType orderType) { this.orderType = orderType; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String transactionReference) { this.transactionReference = transactionReference; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
}
