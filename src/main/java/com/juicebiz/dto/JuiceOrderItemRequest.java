package com.juicebiz.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/** One line in JuiceOrderRequest: flavor id, container id, quantity. Unit price comes from container at order time. */
public class JuiceOrderItemRequest {
    @NotNull(message = "Juice flavor is required")
    private Long juiceFlavorId;

    @NotNull(message = "Container type is required")
    private Long containerTypeId;

    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;

    public Long getJuiceFlavorId() { return juiceFlavorId; }
    public void setJuiceFlavorId(Long juiceFlavorId) { this.juiceFlavorId = juiceFlavorId; }
    public Long getContainerTypeId() { return containerTypeId; }
    public void setContainerTypeId(Long containerTypeId) { this.containerTypeId = containerTypeId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
