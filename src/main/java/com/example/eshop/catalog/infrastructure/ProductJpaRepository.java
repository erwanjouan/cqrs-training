package com.example.eshop.catalog.infrastructure;

import com.example.eshop.catalog.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

interface ProductJpaRepository extends JpaRepository<Product, String> {}
