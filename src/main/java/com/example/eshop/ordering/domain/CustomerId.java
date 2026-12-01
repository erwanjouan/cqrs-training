package com.example.eshop.ordering.domain;

/**
 * Value Object representing a reference to a Customer.
 * The Customer aggregate lives in an Identity bounded context (not modelled here).
 * We only carry the ID across the BC boundary — a classic anti-corruption pattern.
 */
public record CustomerId(String value) {

    public CustomerId {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("CustomerId cannot be blank");
    }

    public static CustomerId of(String v) { return new CustomerId(v); }
}
