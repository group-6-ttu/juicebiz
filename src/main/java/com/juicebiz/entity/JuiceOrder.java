package com.juicebiz.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * One juice order placed by a customer. Stored in "juice_orders" table.
 * - orderNumber: human-readable id (e.g. JO-00001) shown to customer and in emails.
 * - totalAmount: sum of all line subtotals (computed when order is created).
 * - amountPaid: increases each time the customer makes a payment; when it reaches 50%+, status can become PARTIAL_PAID.
 * - status: lifecycle is PENDING → PARTIAL_PAID → IN_PRODUCTION → READY → DELIVERED (or CANCELLED).
 * - items: line items (flavor + container + quantity); cascade = ALL so saving the order saves/updates items.
 */
@Entity
@Table(name = "juice_orders")
public class JuiceOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "amount_paid", precision = 12, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JuiceOrderStatus status = JuiceOrderStatus.PENDING;

    @Column(name = "delivery_date")
    private LocalDate deliveryDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "juiceOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<JuiceOrderItem> items = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }
    public User getCustomer() { return customer; }
    public void setCustomer(User customer) { this.customer = customer; }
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
    public List<JuiceOrderItem> getItems() { return items; }
    public void setItems(List<JuiceOrderItem> items) { this.items = items; }
}
