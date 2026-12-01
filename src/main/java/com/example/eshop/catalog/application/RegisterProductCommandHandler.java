package com.example.eshop.catalog.application;

import com.example.eshop.catalog.domain.*;
import com.example.eshop.shared.cqrs.CommandHandler;
import com.example.eshop.shared.domain.DomainEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * ═══════════════════════════════════════════════
 *  CQRS CONCEPT: Command Handler (write side)
 * ═══════════════════════════════════════════════
 *
 * Orchestrates the write path:
 *   1. Create / load the aggregate
 *   2. Call the domain method (invariants enforced inside)
 *   3. Persist via the repository
 *   4. Publish domain events so projections can update
 *
 * The handler NEVER returns data — use a Query for that.
 */
@Component
public class RegisterProductCommandHandler implements CommandHandler<RegisterProductCommand> {

    private final ProductRepository      productRepository;
    private final ApplicationEventPublisher eventPublisher;

    public RegisterProductCommandHandler(ProductRepository productRepository,
                                         ApplicationEventPublisher eventPublisher) {
        this.productRepository = productRepository;
        this.eventPublisher    = eventPublisher;
    }

    @Override
    @Transactional
    public void handle(RegisterProductCommand command) {
        ProductId productId = ProductId.generate();
        Money     price     = Money.euros(command.price());

        Product product = Product.register(productId, command.name(), price, command.stock());
        productRepository.save(product);

        for (DomainEvent event : product.pullDomainEvents()) {
            eventPublisher.publishEvent(event);
        }
    }
}
