package com.example.eshop.ordering.application;

import com.example.eshop.ordering.domain.*;
import com.example.eshop.shared.cqrs.CommandHandler;
import com.example.eshop.shared.domain.DomainEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class PlaceOrderCommandHandler implements CommandHandler<PlaceOrderCommand> {

    private final OrderRepository        orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PlaceOrderCommandHandler(OrderRepository orderRepository,
                                     ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher  = eventPublisher;
    }

    @Override
    @Transactional
    public void handle(PlaceOrderCommand command) {
        OrderId    orderId    = OrderId.generate();
        CustomerId customerId = CustomerId.of(command.customerId());

        List<Order.OrderLine> lines = command.items().stream()
            .map(i -> new Order.OrderLine(i.productId(), i.quantity(), i.unitPrice()))
            .toList();

        Order order = Order.place(orderId, customerId, lines);
        orderRepository.save(order);

        for (DomainEvent event : order.pullDomainEvents()) {
            eventPublisher.publishEvent(event);
        }
    }
}
