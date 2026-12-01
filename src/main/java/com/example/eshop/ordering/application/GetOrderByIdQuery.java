package com.example.eshop.ordering.application;

import com.example.eshop.shared.cqrs.Query;
import java.util.Optional;

public record GetOrderByIdQuery(String orderId) implements Query<Optional<OrderView>> {}
