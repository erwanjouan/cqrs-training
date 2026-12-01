package com.example.eshop.catalog.application;

import com.example.eshop.shared.cqrs.Query;
import java.util.Optional;

public record GetProductByIdQuery(String productId) implements Query<Optional<ProductView>> {}
