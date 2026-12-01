package com.example.eshop.catalog.domain;

import com.example.eshop.shared.domain.AggregateRoot;
import com.example.eshop.shared.domain.DomainException;
import jakarta.persistence.*;

/**
 * ═══════════════════════════════════════════════
 *  DDD CONCEPT: Aggregate Root — Catalog BC
 * ═══════════════════════════════════════════════
 *
 * Product is the Aggregate Root of the Catalog Bounded Context.
 * It owns its invariants:
 *   • name must not be blank
 *   • initial stock cannot be negative
 *   • price must be non-negative
 *
 * Note on Ubiquitous Language: we "register" a product (domain term),
 * not "create" or "insert" (technical terms).
 *
 * Note on Bounded Context: "Product" means something different here
 * (a saleable item with stock) than in the Ordering BC (a line in an order).
 * Each BC owns its own model of the same real-world concept.
 */
@Entity
@Table(name = "products")
public class Product extends AggregateRoot {

    @Id
    private String id;

    private String name;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "amount",   column = @Column(name = "price_amount")),
        @AttributeOverride(name = "currency", column = @Column(name = "price_currency"))
    })
    private Money price;

    private int stockQuantity;

    protected Product() {} // required by JPA

    /** Factory method — enforces all invariants before construction. */
    public static Product register(ProductId productId, String name, Money price, int initialStock) {
        if (name == null || name.isBlank())  throw new DomainException("Product name is required");
        if (initialStock < 0)                throw new DomainException("Initial stock cannot be negative");

        Product product = new Product();
        product.id            = productId.value();
        product.name          = name;
        product.price         = price;
        product.stockQuantity = initialStock;

        product.registerEvent(new ProductRegisteredEvent(productId, name, price, initialStock));
        return product;
    }

    public ProductId getProductId()   { return new ProductId(id); }
    public String    getName()        { return name; }
    public Money     getPrice()       { return price; }
    public int       getStockQuantity(){ return stockQuantity; }
}
