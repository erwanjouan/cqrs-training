package com.example.eshop.catalog.infrastructure;

import com.example.eshop.catalog.domain.Product;
import com.example.eshop.catalog.domain.ProductId;
import com.example.eshop.catalog.domain.ProductRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Adapter: bridges the domain-defined ProductRepository port
 * to the Spring Data JPA implementation.
 * The domain layer never knows Spring Data exists.
 */
@Repository
public class ProductRepositoryAdapter implements ProductRepository {

    private final ProductJpaRepository jpa;

    public ProductRepositoryAdapter(ProductJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Product product) {
        jpa.save(product);
    }

    @Override
    public Optional<Product> findById(ProductId productId) {
        return jpa.findById(productId.value());
    }

    @Override
    public List<Product> findAll() {
        return jpa.findAll();
    }
}
