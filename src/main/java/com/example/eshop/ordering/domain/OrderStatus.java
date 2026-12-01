package com.example.eshop.ordering.domain;

/**
 * Value Object (enum) — part of the Ubiquitous Language of the Ordering BC.
 * "PENDING" and "CONFIRMED" are terms the business uses, not technical states.
 */
public enum OrderStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}
