package com.example.eshop.catalog.domain;

import java.util.UUID;

/**
 * Value Object: identity of a Product in the Catalog BC.
 * Immutable by design (record). Equality is by value, not reference.
 */
public record ProductId(String value) {

    public ProductId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("ProductId cannot be blank");
    }

    public static ProductId generate() {
        return new ProductId(UUID.randomUUID().toString());
    }

    public static ProductId of(String value) {
        return new ProductId(value);
    }
}
