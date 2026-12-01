package com.example.eshop.ordering.read;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

@Embeddable
public class OrderItemProjection {

    private String     productId;
    private int        quantity;
    private BigDecimal unitPrice;

    protected OrderItemProjection() {}

    public OrderItemProjection(String productId, int quantity, BigDecimal unitPrice) {
        this.productId = productId;
        this.quantity  = quantity;
        this.unitPrice = unitPrice;
    }

    public String     productId() { return productId; }
    public int        quantity()  { return quantity; }
    public BigDecimal unitPrice() { return unitPrice; }
}
