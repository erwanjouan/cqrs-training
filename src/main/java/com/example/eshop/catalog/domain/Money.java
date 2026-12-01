package com.example.eshop.catalog.domain;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;

/**
 * Value Object representing a monetary amount with currency.
 * @Embeddable so JPA can store it inline in the Product table.
 */
@Embeddable
public class Money {

    private BigDecimal amount;
    private String currency;

    protected Money() {} // required by JPA

    public Money(BigDecimal amount, String currency) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Money amount must be non-negative");
        if (currency == null || currency.isBlank())
            throw new IllegalArgumentException("Currency is required");
        this.amount = amount;
        this.currency = currency;
    }

    public static Money euros(BigDecimal amount) {
        return new Money(amount, "EUR");
    }

    public static Money euros(String amount) {
        return euros(new BigDecimal(amount));
    }

    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }

    @Override
    public String toString() { return amount + " " + currency; }
}
