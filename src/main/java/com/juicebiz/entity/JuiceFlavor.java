package com.juicebiz.entity;

import jakarta.persistence.*;

/**
 * A juice flavor (e.g. Mango, Orange). Stored in "juice_flavors" table.
 * Customers pick one flavor per order line. Only flavors with isActive = true are shown in the shop.
 * Admin can add/edit/deactivate flavors via AdminJuiceController.
 */
@Entity
@Table(name = "juice_flavors")
public class JuiceFlavor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
