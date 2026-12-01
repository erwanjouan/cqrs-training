package com.example.eshop.ordering.application;

import com.example.eshop.shared.cqrs.Query;
import java.util.List;

public record GetOrdersByCustomerQuery(String customerId) implements Query<List<OrderView>> {}
