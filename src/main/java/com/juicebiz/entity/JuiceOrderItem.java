package com.juicebiz.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * One line in a juice order. Stored in "juice_order_items" table.
 * Example: "Mango, Small Bottle, quantity 10". unitPrice is taken from the container at order time;
 * subtotal = unitPrice × quantity. Flavor does not change price; only container size does.
 */
@Entity
@Table(name = "juice_order_items")
public class JuiceOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "juice_order_id", nullable = false)
    private JuiceOrder juiceOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "juice_flavor_id", nullable = false)
    private JuiceFlavor juiceFlavor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "container_type_id", nullable = false)
    private ContainerType containerType;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public JuiceOrder getJuiceOrder() { return juiceOrder; }
    public void setJuiceOrder(JuiceOrder juiceOrder) { this.juiceOrder = juiceOrder; }
    public JuiceFlavor getJuiceFlavor() { return juiceFlavor; }
    public void setJuiceFlavor(JuiceFlavor juiceFlavor) { this.juiceFlavor = juiceFlavor; }
    public ContainerType getContainerType() { return containerType; }
    public void setContainerType(ContainerType containerType) { this.containerType = containerType; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}
