package edu.classproject.notification;

import java.util.Map;

public class ConsoleNotificationService implements NotificationService {

    private static final Map<NotificationEvent, String> MESSAGES = Map.of(
            NotificationEvent.ORDER_CONFIRMED, "Your order has been confirmed.",
            NotificationEvent.PAYMENT_FAILED,  "Payment failed. Please retry.",
            NotificationEvent.OUT_FOR_DELIVERY,"Your order is on the way!",
            NotificationEvent.DELIVERED,       "Your order has been delivered. Enjoy!"
    );

    private final NotificationChannel channel;

    /** Default constructor — keeps existing callers working with no changes. */
    public ConsoleNotificationService() {
        this.channel = new ConsoleNotificationChannel();
    }

    /** Constructor for injecting any channel (console, mock, email stub). */
    public ConsoleNotificationService(NotificationChannel channel) {
        this.channel = channel;
    }

    @Override
    public void notifyUser(String userId, String message) {
        safeDeliver(userId, message);
    }

    @Override
    public void notify(String userId, String orderId, NotificationEvent event) {
        String message = MESSAGES.getOrDefault(event, event.name());
        safeDeliver(userId, "[Order " + orderId + "] " + message);
    }

    private void safeDeliver(String userId, String message) {
        try {
            channel.deliver(userId, message);
        } catch (Exception ignored) {
            // delivery failure must never crash core flow
        }
    }
}
