package com.example.eshop.catalog.read;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductProjectionRepository extends JpaRepository<ProductProjection, Long> {
    Optional<ProductProjection> findByProductId(String productId);
}
