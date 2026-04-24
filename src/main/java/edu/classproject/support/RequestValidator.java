package edu.classproject.support;

public class RequestValidator {

    public void validateSupportRequest(String userId, String issueDescription) {
        if (userId == null || userId.isBlank())
            throw new IllegalArgumentException("User ID must not be null or empty");
        if (issueDescription == null || issueDescription.isBlank())
            throw new IllegalArgumentException("Issue description must not be null or empty");
    }

    public void validateRefundRequest(String orderId, String userId, double amount, String reason) {
        if (userId == null || userId.isBlank())
            throw new IllegalArgumentException("User ID must not be null or empty");
        if (orderId == null || orderId.isBlank())
            throw new IllegalArgumentException("Order ID must not be null or empty");
        if (amount <= 0)
            throw new IllegalArgumentException("Refund amount must be greater than 0");
        if (reason == null || reason.isBlank())
            throw new IllegalArgumentException("Reason must not be null or empty");
    }
}
