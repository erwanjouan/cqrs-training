package com.example.eshop;

import com.example.eshop.catalog.application.RegisterProductCommand;
import com.example.eshop.shared.cqrs.CommandBus;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class EshopApplication {

    public static void main(String[] args) {
        SpringApplication.run(EshopApplication.class, args);
    }

    /**
     * Seeds sample catalog products so the app is ready to explore on startup.
     * To place an order: GET /catalog/products to find IDs, then POST /ordering/orders.
     */
    @Bean
    CommandLineRunner seedData(CommandBus commandBus) {
        return args -> {
            commandBus.dispatch(new RegisterProductCommand("Laptop Pro 15",       new BigDecimal("1299.99"), 20));
            commandBus.dispatch(new RegisterProductCommand("Wireless Mouse",      new BigDecimal("49.99"),   100));
            commandBus.dispatch(new RegisterProductCommand("Mechanical Keyboard", new BigDecimal("89.99"),   50));
            commandBus.dispatch(new RegisterProductCommand("USB-C Hub",           new BigDecimal("34.99"),   75));
        };
    }
}
