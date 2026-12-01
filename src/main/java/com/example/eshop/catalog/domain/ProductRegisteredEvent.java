package com.example.eshop.catalog.domain;

import com.example.eshop.shared.domain.DomainEvent;

/**
 * Domain Event raised when a new Product is registered in the Catalog.
 * Consumed by the read-side projector to update the query store.
 */
public class ProductRegisteredEvent extends DomainEvent {

    private final ProductId productId;
    private final String    name;
    private final Money     price;
    private final int       initialStock;

    public ProductRegisteredEvent(ProductId productId, String name, Money price, int initialStock) {
        super();
        this.productId    = productId;
        this.name         = name;
        this.price        = price;
        this.initialStock = initialStock;
    }

    public ProductId getProductId()  { return productId; }
    public String    getName()       { return name; }
    public Money     getPrice()      { return price; }
    public int       getInitialStock(){ return initialStock; }
}
