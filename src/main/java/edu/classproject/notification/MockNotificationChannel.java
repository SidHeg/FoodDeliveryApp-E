package edu.classproject.notification;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory channel that captures all messages. Use in tests to assert
 * what was sent. Also acts as the email/SMS stub referenced in acceptance criteria.
 */
public class MockNotificationChannel implements NotificationChannel {

    private final List<String> deliveredMessages = new ArrayList<>();
    private boolean shouldFail = false;

    /** Configure this channel to simulate a delivery failure. */
    public void setFailing(boolean fail) {
        this.shouldFail = fail;
    }

    @Override
    public boolean deliver(String userId, String message) {
        if (shouldFail) return false;
        deliveredMessages.add(userId + ":" + message);
        return true;
    }

    public List<String> getDeliveredMessages() {
        return Collections.unmodifiableList(deliveredMessages);
    }

    public void clear() {
        deliveredMessages.clear();
    }
}
