package edu.classproject.support;

import java.util.Set;

public class MockOrderService {
    private static final Set<String> VALID_ORDERS = Set.of("order1", "order2", "order3");

    public boolean orderExists(String orderId) {
        return orderId != null && VALID_ORDERS.contains(orderId);
    }
}
