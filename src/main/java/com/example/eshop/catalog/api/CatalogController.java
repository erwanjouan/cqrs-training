package com.example.eshop.catalog.api;

import com.example.eshop.catalog.application.*;
import com.example.eshop.shared.cqrs.CommandBus;
import com.example.eshop.shared.cqrs.QueryBus;
import com.example.eshop.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/catalog/products")
public class CatalogController {

    private final CommandBus commandBus;
    private final QueryBus   queryBus;

    public CatalogController(CommandBus commandBus, QueryBus queryBus) {
        this.commandBus = commandBus;
        this.queryBus   = queryBus;
    }

    // ── Commands (write side) ────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void registerProduct(@RequestBody RegisterProductRequest req) {
        commandBus.dispatch(new RegisterProductCommand(req.name(), req.price(), req.stock()));
    }

    // ── Queries (read side) ──────────────────────────────────────────────────

    @GetMapping
    public List<ProductView> getAllProducts() {
        return queryBus.dispatch(new GetAllProductsQuery());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductView> getProductById(@PathVariable String id) {
        return queryBus.<GetProductByIdQuery, java.util.Optional<ProductView>>dispatch(new GetProductByIdQuery(id))
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    // ── Exception handling ───────────────────────────────────────────────────

    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleDomainException(DomainException ex) {
        return ex.getMessage();
    }

    // ── Request DTO ──────────────────────────────────────────────────────────

    public record RegisterProductRequest(String name, BigDecimal price, int stock) {}
}
