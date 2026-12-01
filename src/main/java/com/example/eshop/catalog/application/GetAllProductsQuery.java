package com.example.eshop.catalog.application;

import com.example.eshop.shared.cqrs.Query;
import java.util.List;

public record GetAllProductsQuery() implements Query<List<ProductView>> {}
