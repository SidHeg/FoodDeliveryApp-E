package edu.classproject.notification;

/**
 * Sends lifecycle notifications to users.
 *
 * Integration points:
 * - Called by OrderService on ORDER_CONFIRMED and PAYMENT_FAILED.
 * - Called by TrackingService on OUT_FOR_DELIVERY and DELIVERED.
 *
 * Delivery failure must never crash the calling service.
 */
public interface NotificationService {

    /** Legacy single-arg notify — kept for existing callers (DefaultOrderService). */
    void notifyUser(String userId, String message);

    /**
     * Sends a structured notification for a specific order lifecycle event.
     * Implementations must not throw even if the channel fails.
     */
    void notify(String userId, String orderId, NotificationEvent event);
}
