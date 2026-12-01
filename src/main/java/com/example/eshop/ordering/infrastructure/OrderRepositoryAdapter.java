package com.example.eshop.ordering.infrastructure;

import com.example.eshop.ordering.domain.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository jpa;

    public OrderRepositoryAdapter(OrderJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Order order) {
        jpa.save(order);
    }

    @Override
    public Optional<Order> findById(OrderId orderId) {
        return jpa.findById(orderId.value());
    }

    @Override
    public List<Order> findByCustomerId(CustomerId customerId) {
        return jpa.findByCustomerId(customerId.value());
    }
}
