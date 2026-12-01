package com.example.eshop.catalog.read;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * ═══════════════════════════════════════════════
 *  CQRS CONCEPT: Projection (Read Model store)
 * ═══════════════════════════════════════════════
 *
 * This table is the query-side store for products.
 * It is populated and kept up-to-date by listening to domain events
 * (see ProductProjectionUpdater), NOT by reading the write-side Product table.
 *
 * In a real system the read store could be a different database entirely
 * (e.g. Elasticsearch, Redis). Here we use a separate H2 table for simplicity.
 */
@Entity
@Table(name = "product_projections")
public class ProductProjection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String productId;

    private String     name;
    private BigDecimal priceAmount;
    private String     priceCurrency;
    private int        stockQuantity;

    protected ProductProjection() {}

    public ProductProjection(String productId, String name,
                              BigDecimal priceAmount, String priceCurrency,
                              int stockQuantity) {
        this.productId     = productId;
        this.name          = name;
        this.priceAmount   = priceAmount;
        this.priceCurrency = priceCurrency;
        this.stockQuantity = stockQuantity;
    }

    public Long       getId()           { return id; }
    public String     getProductId()    { return productId; }
    public String     getName()         { return name; }
    public BigDecimal getPriceAmount()  { return priceAmount; }
    public String     getPriceCurrency(){ return priceCurrency; }
    public int        getStockQuantity(){ return stockQuantity; }
}
