package com.example.eshop.ordering.application;

import com.example.eshop.shared.cqrs.Command;

public record ConfirmOrderCommand(String orderId) implements Command {}
