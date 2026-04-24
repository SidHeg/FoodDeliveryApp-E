package edu.classproject.support;

import java.util.Set;

public class MockPaymentService {
    // Orders that have been paid
    private static final Set<String> PAID_ORDERS = Set.of("order1", "order2");

    public boolean isPaid(String orderId) {
        return orderId != null && PAID_ORDERS.contains(orderId);
    }
}
