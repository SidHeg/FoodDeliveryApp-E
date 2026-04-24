package edu.classproject.support;

public class StatusManager {

    public void approve(RefundRequest request) {
        request.setStatus(RequestStatus.APPROVED);
    }

    public void reject(RefundRequest request, String reason) {
        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(reason);
    }

    public void resolve(SupportRequest request) {
        request.setStatus(RequestStatus.RESOLVED);
    }
}
