package com.example.eshop.ordering.application;

import com.example.eshop.ordering.domain.*;
import com.example.eshop.shared.cqrs.CommandHandler;
import com.example.eshop.shared.domain.DomainEvent;
import com.example.eshop.shared.domain.DomainException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ConfirmOrderCommandHandler implements CommandHandler<ConfirmOrderCommand> {

    private final OrderRepository        orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ConfirmOrderCommandHandler(OrderRepository orderRepository,
                                       ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher  = eventPublisher;
    }

    @Override
    @Transactional
    public void handle(ConfirmOrderCommand command) {
        Order order = orderRepository.findById(OrderId.of(command.orderId()))
            .orElseThrow(() -> new DomainException("Order not found: " + command.orderId()));

        order.confirm();
        orderRepository.save(order);

        for (DomainEvent event : order.pullDomainEvents()) {
            eventPublisher.publishEvent(event);
        }
    }
}
