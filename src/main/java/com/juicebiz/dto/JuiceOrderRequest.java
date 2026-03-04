package com.juicebiz.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/** Body of POST /api/juices/orders. Each item has flavorId, containerId, quantity; deliveryDate must be in the future. */
public class JuiceOrderRequest {

    @Valid
    @NotNull(message = "At least one item required")
    private List<JuiceOrderItemRequest> items;

    @NotNull(message = "Delivery date is required")
    @Future(message = "Delivery date must be in the future")
    private LocalDate deliveryDate;

    public List<JuiceOrderItemRequest> getItems() { return items; }
    public void setItems(List<JuiceOrderItemRequest> items) { this.items = items; }
    public LocalDate getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(LocalDate deliveryDate) { this.deliveryDate = deliveryDate; }
}
