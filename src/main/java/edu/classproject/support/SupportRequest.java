package edu.classproject.support;

public class SupportRequest {
    private final String requestId;
    private final String userId;
    private final String issueDescription;
    private RequestStatus status;

    public SupportRequest(String requestId, String userId, String issueDescription) {
        this.requestId = requestId;
        this.userId = userId;
        this.issueDescription = issueDescription;
        this.status = RequestStatus.PENDING;
    }

    public String getRequestId()       { return requestId; }
    public String getUserId()          { return userId; }
    public String getIssueDescription(){ return issueDescription; }
    public RequestStatus getStatus()   { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "SupportRequest{id=" + requestId + ", userId=" + userId + ", status=" + status + "}";
    }
}
