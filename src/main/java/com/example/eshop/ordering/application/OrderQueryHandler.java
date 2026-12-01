package com.example.eshop.ordering.application;

import com.example.eshop.ordering.read.OrderProjection;
import com.example.eshop.ordering.read.OrderProjectionRepository;
import com.example.eshop.shared.cqrs.QueryHandler;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class OrderQueryHandler {

    @Component
    public static class GetById
            implements QueryHandler<GetOrderByIdQuery, Optional<OrderView>> {

        private final OrderProjectionRepository projections;

        public GetById(OrderProjectionRepository projections) {
            this.projections = projections;
        }

        @Override
        public Optional<OrderView> handle(GetOrderByIdQuery query) {
            return projections.findByOrderId(query.orderId()).map(OrderQueryHandler::toView);
        }
    }

    @Component
    public static class GetByCustomer
            implements QueryHandler<GetOrdersByCustomerQuery, List<OrderView>> {

        private final OrderProjectionRepository projections;

        public GetByCustomer(OrderProjectionRepository projections) {
            this.projections = projections;
        }

        @Override
        public List<OrderView> handle(GetOrdersByCustomerQuery query) {
            return projections.findByCustomerId(query.customerId()).stream()
                .map(OrderQueryHandler::toView)
                .toList();
        }
    }

    static OrderView toView(OrderProjection p) {
        List<OrderView.ItemView> items = p.getItems().stream()
            .map(i -> new OrderView.ItemView(
                i.productId(), i.quantity(), i.unitPrice(),
                i.unitPrice().multiply(BigDecimal.valueOf(i.quantity()))))
            .toList();

        BigDecimal total = items.stream()
            .map(OrderView.ItemView::subtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new OrderView(p.getOrderId(), p.getCustomerId(), p.getStatus(),
                             items, total, p.getPlacedAt().toString());
    }
}
