package com.example.eshop.catalog.application;

import java.math.BigDecimal;

/**
 * ═══════════════════════════════════════════════
 *  CQRS CONCEPT: Read Model
 * ═══════════════════════════════════════════════
 *
 * ProductView is the query-side representation of a product.
 * It is NOT the Product aggregate — it is a flat, display-optimised projection.
 * It may contain computed fields and denormalised data the aggregate doesn't hold.
 */
public record ProductView(
    String     productId,
    String     name,
    BigDecimal price,
    String     currency,
    int        stockQuantity
) {}
