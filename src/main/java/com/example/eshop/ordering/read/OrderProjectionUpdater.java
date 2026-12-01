package com.example.eshop.ordering.read;

import com.example.eshop.ordering.domain.OrderConfirmedEvent;
import com.example.eshop.ordering.domain.OrderPlacedEvent;
import com.example.eshop.shared.domain.DomainException;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Projector for the Ordering read model.
 * Each event method brings the projection up-to-date with the latest write-side state.
 */
@Component
public class OrderProjectionUpdater {

    private final OrderProjectionRepository repository;

    public OrderProjectionUpdater(OrderProjectionRepository repository) {
        this.repository = repository;
    }

    @EventListener
    public void on(OrderPlacedEvent event) {
        OrderProjection projection = new OrderProjection(
            event.getOrderId().value(),
            event.getCustomerId().value(),
            "PENDING",
            event.getPlacedAt()
        );
        for (OrderPlacedEvent.ItemSnapshot item : event.getItems()) {
            projection.addItem(item.productId(), item.quantity(), item.unitPrice());
        }
        repository.save(projection);
    }

    @EventListener
    public void on(OrderConfirmedEvent event) {
        OrderProjection projection = repository.findByOrderId(event.getOrderId().value())
            .orElseThrow(() -> new DomainException("Projection not found for order: " + event.getOrderId().value()));
        projection.setStatus("CONFIRMED");
        repository.save(projection);
    }
}
