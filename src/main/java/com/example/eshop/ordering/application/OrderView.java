package com.example.eshop.ordering.application;

import java.math.BigDecimal;
import java.util.List;

/** Read model for an Order — flat and query-optimised. */
public record OrderView(
    String            orderId,
    String            customerId,
    String            status,
    List<ItemView>    items,
    BigDecimal        totalAmount,
    String            placedAt
) {
    public record ItemView(String productId, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {}
}
