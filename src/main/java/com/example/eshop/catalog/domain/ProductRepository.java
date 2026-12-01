package com.example.eshop.catalog.domain;

import java.util.List;
import java.util.Optional;

/**
 * ═══════════════════════════════════════════════
 *  DDD CONCEPT: Repository Port (Hexagonal Architecture)
 * ═══════════════════════════════════════════════
 *
 * This interface lives in the DOMAIN layer and speaks domain language.
 * The infrastructure layer provides the concrete JPA implementation.
 * The domain never imports Spring Data or JPA — it stays pure.
 */
public interface ProductRepository {
    void save(Product product);
    Optional<Product> findById(ProductId productId);
    List<Product> findAll();
}
