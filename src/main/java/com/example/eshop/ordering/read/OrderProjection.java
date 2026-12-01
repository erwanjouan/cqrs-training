package com.example.eshop.ordering.read;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Read model for Orders — updated via domain events, never via the write path.
 * Items are stored as a separate embeddable collection for query convenience.
 */
@Entity
@Table(name = "order_projections")
public class OrderProjection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderId;

    private String  customerId;
    private String  status;
    private Instant placedAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_projection_items",
                     joinColumns = @JoinColumn(name = "order_projection_id"))
    private List<OrderItemProjection> items = new ArrayList<>();

    protected OrderProjection() {}

    public OrderProjection(String orderId, String customerId, String status, Instant placedAt) {
        this.orderId    = orderId;
        this.customerId = customerId;
        this.status     = status;
        this.placedAt   = placedAt;
    }

    public void addItem(String productId, int quantity, BigDecimal unitPrice) {
        items.add(new OrderItemProjection(productId, quantity, unitPrice));
    }

    public void setStatus(String status) { this.status = status; }

    public Long       getId()         { return id; }
    public String     getOrderId()    { return orderId; }
    public String     getCustomerId() { return customerId; }
    public String     getStatus()     { return status; }
    public Instant    getPlacedAt()   { return placedAt; }
    public List<OrderItemProjection> getItems() { return items; }
}
