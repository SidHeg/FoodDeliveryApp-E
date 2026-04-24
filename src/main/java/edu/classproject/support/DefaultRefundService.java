package edu.classproject.support;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DefaultRefundService implements IRefundService {

    private final MockUserService userService;
    private final MockOrderService orderService;
    private final MockPaymentService paymentService;
    private final RequestValidator validator;
    private final RefundCalculator calculator;
    private final StatusManager statusManager;
    private final Map<String, RefundRequest> store = new HashMap<>();

    public DefaultRefundService(MockUserService userService,
                                 MockOrderService orderService,
                                 MockPaymentService paymentService,
                                 RequestValidator validator,
                                 RefundCalculator calculator,
                                 StatusManager statusManager) {
        this.userService = userService;
        this.orderService = orderService;
        this.paymentService = paymentService;
        this.validator = validator;
        this.calculator = calculator;
        this.statusManager = statusManager;
    }

    @Override
    public RefundRequest requestRefund(String orderId, String userId, double amount, String reason) {
        validator.validateRefundRequest(orderId, userId, amount, reason);

        String id = "RF-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        RefundRequest req = new RefundRequest(id, orderId, userId, amount, reason);
        store.put(id, req);
        return req;
    }

    @Override
    public RefundRequest processRefund(String refundId) {
        RefundRequest req = store.get(refundId);
        if (req == null)
            throw new IllegalArgumentException("Refund request not found: " + refundId);

        if (!userService.isValidUser(req.getUserId())) {
            statusManager.reject(req, "Invalid user");
            return req;
        }
        if (!orderService.orderExists(req.getOrderId())) {
            statusManager.reject(req, "Order not found");
            return req;
        }
        if (!paymentService.isPaid(req.getOrderId())) {
            statusManager.reject(req, "Order not paid — refund not eligible");
            return req;
        }
        if (!calculator.isWithinLimit(req.getAmount())) {
            statusManager.reject(req, "Refund amount exceeds allowed limit");
            return req;
        }

        statusManager.approve(req);
        return req;
    }

    @Override
    public RequestStatus getRefundStatus(String refundId) {
        RefundRequest req = store.get(refundId);
        if (req == null)
            throw new IllegalArgumentException("Refund request not found: " + refundId);
        return req.getStatus();
    }
}
