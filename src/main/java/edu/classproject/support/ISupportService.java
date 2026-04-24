package edu.classproject.support;

public interface ISupportService {
    SupportRequest createSupportRequest(String userId, String issueDescription);
    SupportRequest resolveSupportRequest(String requestId);
    RequestStatus getRequestStatus(String requestId);
}
