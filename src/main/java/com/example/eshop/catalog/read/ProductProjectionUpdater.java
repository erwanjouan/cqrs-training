package com.example.eshop.catalog.read;

import com.example.eshop.catalog.domain.ProductRegisteredEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * ═══════════════════════════════════════════════
 *  CQRS CONCEPT: Projector / Event Handler
 * ═══════════════════════════════════════════════
 *
 * Listens to domain events from the write side and updates the read model.
 * This is the bridge between the Command side and the Query side.
 *
 * The projector is the ONLY place that writes to the projection table.
 * Query handlers read from it; command handlers never touch it.
 */
@Component
public class ProductProjectionUpdater {

    private final ProductProjectionRepository repository;

    public ProductProjectionUpdater(ProductProjectionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    public void on(ProductRegisteredEvent event) {
        ProductProjection projection = new ProductProjection(
            event.getProductId().value(),
            event.getName(),
            event.getPrice().getAmount(),
            event.getPrice().getCurrency(),
            event.getInitialStock()
        );
        repository.save(projection);
    }
}
