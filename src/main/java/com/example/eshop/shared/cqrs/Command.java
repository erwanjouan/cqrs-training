package com.example.eshop.shared.cqrs;

/**
 * Marker interface for CQRS Commands.
 *
 * A Command expresses an intent to change state.
 * Names are imperative: RegisterProduct, PlaceOrder, ConfirmOrder.
 * One Command → one CommandHandler → one Aggregate.
 */
public interface Command {}
