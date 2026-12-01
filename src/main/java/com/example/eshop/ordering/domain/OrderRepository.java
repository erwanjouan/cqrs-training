package com.example.eshop.ordering.domain;

import java.util.List;
import java.util.Optional;

/** Repository port for the Order aggregate — lives in the domain layer. */
public interface OrderRepository {
    void save(Order order);
    Optional<Order> findById(OrderId orderId);
    List<Order> findByCustomerId(CustomerId customerId);
}
