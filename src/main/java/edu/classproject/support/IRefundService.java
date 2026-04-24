package edu.classproject.support;

public interface IRefundService {
    RefundRequest requestRefund(String orderId, String userId, double amount, String reason);
    RefundRequest processRefund(String refundId);
    RequestStatus getRefundStatus(String refundId);
}
