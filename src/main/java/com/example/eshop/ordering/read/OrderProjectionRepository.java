package com.example.eshop.ordering.read;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderProjectionRepository extends JpaRepository<OrderProjection, Long> {
    Optional<OrderProjection> findByOrderId(String orderId);
    List<OrderProjection> findByCustomerId(String customerId);
}
