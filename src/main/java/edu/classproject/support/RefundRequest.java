package edu.classproject.support;

public class RefundRequest {
    private final String refundId;
    private final String orderId;
    private final String userId;
    private final double amount;
    private final String reason;
    private RequestStatus status;
    private String rejectionReason;

    public RefundRequest(String refundId, String orderId, String userId, double amount, String reason) {
        this.refundId = refundId;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.reason = reason;
        this.status = RequestStatus.PENDING;
    }

    public String getRefundId()        { return refundId; }
    public String getOrderId()         { return orderId; }
    public String getUserId()          { return userId; }
    public double getAmount()          { return amount; }
    public String getReason()          { return reason; }
    public RequestStatus getStatus()   { return status; }
    public String getRejectionReason() { return rejectionReason; }

    public void setStatus(RequestStatus status) { this.status = status; }
    public void setRejectionReason(String reason) { this.rejectionReason = reason; }

    @Override
    public String toString() {
        return "RefundRequest{id=" + refundId + ", orderId=" + orderId + ", status=" + status +
               (rejectionReason != null ? ", reason=" + rejectionReason : "") + "}";
    }
}
