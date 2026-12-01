package com.example.eshop.catalog.application;

import com.example.eshop.shared.cqrs.Command;
import java.math.BigDecimal;

/**
 * Command: RegisterProduct
 * Carries the data needed to register a new product.
 * Immutable (record) — commands are fire-and-forget data bags.
 */
public record RegisterProductCommand(
    String     name,
    BigDecimal price,
    int        stock
) implements Command {}
