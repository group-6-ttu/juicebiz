package com.juicebiz.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Container size and price. Stored in "container_types" table.
 * Example: Pouch 250ml = GHS 3. Price is per unit; the chosen flavor does not change the price.
 * Only active container types are shown in the shop.
 */
@Entity
@Table(name = "container_types")
public class ContainerType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "capacity_ml", nullable = false)
    private Integer capacityMl;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getCapacityMl() { return capacityMl; }
    public void setCapacityMl(Integer capacityMl) { this.capacityMl = capacityMl; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
