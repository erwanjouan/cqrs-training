package com.example.eshop.ordering.infrastructure;

import com.example.eshop.ordering.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface OrderJpaRepository extends JpaRepository<Order, String> {
    List<Order> findByCustomerId(String customerId);
}
