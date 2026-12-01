package com.example.eshop.ordering.domain;

import com.example.eshop.shared.domain.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderPlacedEvent extends DomainEvent {

    private final OrderId    orderId;
    private final CustomerId customerId;
    private final List<ItemSnapshot> items;
    private final Instant    placedAt;

    public OrderPlacedEvent(OrderId orderId, CustomerId customerId,
                             List<OrderItem> items, Instant placedAt) {
        super();
        this.orderId    = orderId;
        this.customerId = customerId;
        this.items      = items.stream()
            .map(i -> new ItemSnapshot(i.getProductId(), i.getQuantity(), i.getUnitPrice()))
            .toList();
        this.placedAt   = placedAt;
    }

    public OrderId       getOrderId()    { return orderId; }
    public CustomerId    getCustomerId() { return customerId; }
    public List<ItemSnapshot> getItems() { return items; }
    public Instant       getPlacedAt()  { return placedAt; }

    /** Snapshot so the event carries all data the projector needs. */
    public record ItemSnapshot(String productId, int quantity, BigDecimal unitPrice) {}
}
