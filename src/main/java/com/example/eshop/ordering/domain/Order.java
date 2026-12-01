package com.example.eshop.ordering.domain;

import com.example.eshop.shared.domain.AggregateRoot;
import com.example.eshop.shared.domain.DomainException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ═══════════════════════════════════════════════
 *  DDD CONCEPT: Aggregate Root — Ordering BC
 * ═══════════════════════════════════════════════
 *
 * Order is the Aggregate Root of the Ordering Bounded Context.
 *
 * Invariants enforced by the aggregate:
 *   • An order must have at least one item
 *   • Only a PENDING order can be confirmed
 *   • Only a PENDING order can be cancelled
 *
 * Ubiquitous Language: we "place" and "confirm" an order — these are the
 * terms the business uses. The code mirrors the domain expert's vocabulary.
 *
 * OrderItems live inside this aggregate boundary: they are accessed through
 * Order, never independently. This protects the invariants above.
 */
@Entity
@Table(name = "orders")
public class Order extends AggregateRoot {

    @Id
    private String id;

    private String customerId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items = new ArrayList<>();

    private Instant placedAt;

    protected Order() {} // JPA

    /** Factory — Ubiquitous Language: "place" an order */
    public static Order place(OrderId orderId, CustomerId customerId, List<OrderLine> lines) {
        if (lines == null || lines.isEmpty())
            throw new DomainException("An order must contain at least one item");

        Order order = new Order();
        order.id         = orderId.value();
        order.customerId = customerId.value();
        order.status     = OrderStatus.PENDING;
        order.placedAt   = Instant.now();

        for (OrderLine line : lines) {
            order.items.add(new OrderItem(line.productId(), line.quantity(), line.unitPrice()));
        }

        order.registerEvent(new OrderPlacedEvent(orderId, customerId, order.items, order.placedAt));
        return order;
    }

    /** Business operation — Ubiquitous Language: "confirm" an order */
    public void confirm() {
        if (status != OrderStatus.PENDING)
            throw new DomainException("Only a PENDING order can be confirmed");
        this.status = OrderStatus.CONFIRMED;
        registerEvent(new OrderConfirmedEvent(getOrderId()));
    }

    public BigDecimal totalAmount() {
        return items.stream()
            .map(OrderItem::subtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public OrderId   getOrderId()    { return new OrderId(id); }
    public CustomerId getCustomerId() { return new CustomerId(customerId); }
    public OrderStatus getStatus()   { return status; }
    public Instant    getPlacedAt()  { return placedAt; }
    public List<OrderItem> getItems(){ return Collections.unmodifiableList(items); }

    /** Input value object for the place() factory — keeps the domain API clean. */
    public record OrderLine(String productId, int quantity, BigDecimal unitPrice) {}
}
