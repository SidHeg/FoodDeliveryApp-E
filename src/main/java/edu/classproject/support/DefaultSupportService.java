package edu.classproject.support;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DefaultSupportService implements ISupportService {

    private final MockUserService userService;
    private final RequestValidator validator;
    private final StatusManager statusManager;
    private final Map<String, SupportRequest> store = new HashMap<>();

    public DefaultSupportService(MockUserService userService,
                                  RequestValidator validator,
                                  StatusManager statusManager) {
        this.userService = userService;
        this.validator = validator;
        this.statusManager = statusManager;
    }

    @Override
    public SupportRequest createSupportRequest(String userId, String issueDescription) {
        validator.validateSupportRequest(userId, issueDescription);
        if (!userService.isValidUser(userId))
            throw new IllegalArgumentException("User not found: " + userId);

        String id = "SR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        SupportRequest req = new SupportRequest(id, userId, issueDescription);
        store.put(id, req);
        return req;
    }

    @Override
    public SupportRequest resolveSupportRequest(String requestId) {
        SupportRequest req = store.get(requestId);
        if (req == null)
            throw new IllegalArgumentException("Support request not found: " + requestId);
        statusManager.resolve(req);
        return req;
    }

    @Override
    public RequestStatus getRequestStatus(String requestId) {
        SupportRequest req = store.get(requestId);
        if (req == null)
            throw new IllegalArgumentException("Support request not found: " + requestId);
        return req.getStatus();
    }
}
