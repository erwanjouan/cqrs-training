package com.example.eshop.ordering.application;

import com.example.eshop.shared.cqrs.Command;
import java.math.BigDecimal;
import java.util.List;

public record PlaceOrderCommand(
    String customerId,
    List<OrderLineRequest> items
) implements Command {

    /** Carries product reference and price the client confirmed at checkout. */
    public record OrderLineRequest(String productId, int quantity, BigDecimal unitPrice) {}
}
