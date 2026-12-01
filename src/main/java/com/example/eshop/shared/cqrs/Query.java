package com.example.eshop.shared.cqrs;

/**
 * Marker interface for CQRS Queries.
 *
 * A Query reads state without modifying it.
 * It returns a read model (projection), never an aggregate.
 * Type parameter R is the result type.
 */
public interface Query<R> {}
