package com.example.eshop.catalog.application;

import com.example.eshop.catalog.read.ProductProjectionRepository;
import com.example.eshop.shared.cqrs.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * ═══════════════════════════════════════════════
 *  CQRS CONCEPT: Query Handlers (read side)
 * ═══════════════════════════════════════════════
 *
 * Reads ONLY from the projection store (read model), never from the write-side
 * Product aggregate. This is the core CQRS separation: writes and reads travel
 * completely independent paths and can be optimised independently.
 */
public class ProductQueryHandler {

    @Component
    public static class GetAll
            implements QueryHandler<GetAllProductsQuery, List<ProductView>> {

        private final ProductProjectionRepository projections;

        public GetAll(ProductProjectionRepository projections) {
            this.projections = projections;
        }

        @Override
        public List<ProductView> handle(GetAllProductsQuery query) {
            return projections.findAll().stream()
                .map(p -> new ProductView(p.getProductId(), p.getName(),
                                         p.getPriceAmount(), p.getPriceCurrency(),
                                         p.getStockQuantity()))
                .toList();
        }
    }

    @Component
    public static class GetById
            implements QueryHandler<GetProductByIdQuery, Optional<ProductView>> {

        private final ProductProjectionRepository projections;

        public GetById(ProductProjectionRepository projections) {
            this.projections = projections;
        }

        @Override
        public Optional<ProductView> handle(GetProductByIdQuery query) {
            return projections.findByProductId(query.productId())
                .map(p -> new ProductView(p.getProductId(), p.getName(),
                                         p.getPriceAmount(), p.getPriceCurrency(),
                                         p.getStockQuantity()));
        }
    }
}
