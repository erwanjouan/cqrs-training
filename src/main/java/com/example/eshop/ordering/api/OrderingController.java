package com.example.eshop.ordering.api;

import com.example.eshop.ordering.application.*;
import com.example.eshop.shared.cqrs.CommandBus;
import com.example.eshop.shared.cqrs.QueryBus;
import com.example.eshop.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/ordering/orders")
public class OrderingController {

    private final CommandBus commandBus;
    private final QueryBus   queryBus;

    public OrderingController(CommandBus commandBus, QueryBus queryBus) {
        this.commandBus = commandBus;
        this.queryBus   = queryBus;
    }

    // ── Commands (write side) ────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void placeOrder(@RequestBody PlaceOrderRequest req) {
        List<PlaceOrderCommand.OrderLineRequest> lines = req.items().stream()
            .map(i -> new PlaceOrderCommand.OrderLineRequest(i.productId(), i.quantity(), i.unitPrice()))
            .toList();
        commandBus.dispatch(new PlaceOrderCommand(req.customerId(), lines));
    }

    @PostMapping("/{id}/confirm")
    @ResponseStatus(HttpStatus.OK)
    public void confirmOrder(@PathVariable String id) {
        commandBus.dispatch(new ConfirmOrderCommand(id));
    }

    // ── Queries (read side) ──────────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<OrderView> getOrder(@PathVariable String id) {
        return queryBus.<GetOrderByIdQuery, java.util.Optional<OrderView>>dispatch(new GetOrderByIdQuery(id))
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<OrderView> getOrdersByCustomer(@RequestParam String customerId) {
        return queryBus.dispatch(new GetOrdersByCustomerQuery(customerId));
    }

    // ── Exception handling ───────────────────────────────────────────────────

    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleDomainException(DomainException ex) {
        return ex.getMessage();
    }

    // ── Request DTOs ─────────────────────────────────────────────────────────

    public record PlaceOrderRequest(String customerId, List<LineItemRequest> items) {}
    public record LineItemRequest(String productId, int quantity, BigDecimal unitPrice) {}
}
