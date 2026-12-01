package com.example.eshop.ordering.domain;

import com.example.eshop.shared.domain.DomainEvent;

public class OrderConfirmedEvent extends DomainEvent {

    private final OrderId orderId;

    public OrderConfirmedEvent(OrderId orderId) {
        super();
        this.orderId = orderId;
    }

    public OrderId getOrderId() { return orderId; }
}
