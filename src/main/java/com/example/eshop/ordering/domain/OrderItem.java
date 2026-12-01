package com.example.eshop.ordering.domain;

import com.example.eshop.shared.domain.DomainException;
import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/**
 * ═══════════════════════════════════════════════
 *  DDD CONCEPT: Entity inside an Aggregate
 * ═══════════════════════════════════════════════
 *
 * OrderItem belongs to the Order aggregate and cannot exist independently.
 * It has no repository. Access always goes through the Order root.
 *
 * Mapped as @Embeddable so JPA stores it in the order_items collection table,
 * reinforcing that it has no identity outside its containing Order.
 */
@Embeddable
public class OrderItem {

    private String     productId;
    private int        quantity;
    private BigDecimal unitPrice;

    protected OrderItem() {} // JPA

    public OrderItem(String productId, int quantity, BigDecimal unitPrice) {
        if (productId == null || productId.isBlank()) throw new DomainException("Product reference is required");
        if (quantity <= 0)                            throw new DomainException("Quantity must be positive");
        if (unitPrice.compareTo(BigDecimal.ZERO) < 0) throw new DomainException("Unit price cannot be negative");
        this.productId = productId;
        this.quantity  = quantity;
        this.unitPrice = unitPrice;
    }

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public String     getProductId() { return productId; }
    public int        getQuantity()  { return quantity; }
    public BigDecimal getUnitPrice() { return unitPrice; }
}
