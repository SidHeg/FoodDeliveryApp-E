package edu.classproject.notification;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DefaultNotificationServiceTest {

    private MockNotificationChannel channel;
    private ConsoleNotificationService service;

    @BeforeEach
    void setUp() {
        channel = new MockNotificationChannel();
        service = new ConsoleNotificationService(channel);
    }

    // ── Criterion 1: notification sent for each required event ───────────────

    @Test
    void notify_shouldDeliver_onOrderConfirmed() {
        service.notify("USR-1", "ORD-1", NotificationEvent.ORDER_CONFIRMED);

        assertEquals(1, channel.getDeliveredMessages().size());
        assertTrue(channel.getDeliveredMessages().get(0).contains("USR-1"));
    }

    @Test
    void notify_shouldDeliver_onPaymentFailed() {
        service.notify("USR-1", "ORD-1", NotificationEvent.PAYMENT_FAILED);

        assertEquals(1, channel.getDeliveredMessages().size());
        assertTrue(channel.getDeliveredMessages().get(0).contains("Payment failed"));
    }

    @Test
    void notify_shouldDeliver_onOutForDelivery() {
        service.notify("USR-1", "ORD-1", NotificationEvent.OUT_FOR_DELIVERY);

        assertEquals(1, channel.getDeliveredMessages().size());
        assertTrue(channel.getDeliveredMessages().get(0).contains("on the way"));
    }

    @Test
    void notify_shouldDeliver_onDelivered() {
        service.notify("USR-1", "ORD-1", NotificationEvent.DELIVERED);

        assertEquals(1, channel.getDeliveredMessages().size());
        assertTrue(channel.getDeliveredMessages().get(0).contains("delivered"));
    }

    @Test
    void notify_messageShouldIncludeOrderId() {
        service.notify("USR-1", "ORD-99", NotificationEvent.ORDER_CONFIRMED);

        assertTrue(channel.getDeliveredMessages().get(0).contains("ORD-99"));
    }

    // ── Criterion 2: channel abstraction works (console / mock / stub) ───────

    @Test
    void channelAbstraction_consoleShouldBeDefaultChannel() {
        // No-arg constructor should wire up ConsoleNotificationChannel without throwing
        ConsoleNotificationService defaultService = new ConsoleNotificationService();
        assertDoesNotThrow(() -> defaultService.notify("USR-1", "ORD-1", NotificationEvent.ORDER_CONFIRMED));
    }

    @Test
    void channelAbstraction_mockChannelCapturesMessages() {
        service.notifyUser("USR-2", "hello");

        assertEquals(1, channel.getDeliveredMessages().size());
        assertTrue(channel.getDeliveredMessages().get(0).contains("hello"));
    }

    @Test
    void channelAbstraction_differentChannelsAreInterchangeable() {
        MockNotificationChannel anotherChannel = new MockNotificationChannel();
        ConsoleNotificationService svc2 = new ConsoleNotificationService(anotherChannel);

        svc2.notify("USR-3", "ORD-3", NotificationEvent.DELIVERED);

        assertEquals(0, channel.getDeliveredMessages().size()); // original untouched
        assertEquals(1, anotherChannel.getDeliveredMessages().size());
    }

    // ── Criterion 3: delivery failure must not crash core flow ───────────────

    @Test
    void failingChannel_shouldNotThrow_onNotify() {
        channel.setFailing(true);

        assertDoesNotThrow(() -> service.notify("USR-1", "ORD-1", NotificationEvent.ORDER_CONFIRMED));
    }

    @Test
    void failingChannel_shouldNotThrow_onNotifyUser() {
        channel.setFailing(true);

        assertDoesNotThrow(() -> service.notifyUser("USR-1", "something"));
    }

    @Test
    void throwingChannel_shouldNotCrashCoreFlow() {
        NotificationChannel explosive = (userId, msg) -> { throw new RuntimeException("network down"); };
        ConsoleNotificationService svc = new ConsoleNotificationService(explosive);

        assertDoesNotThrow(() -> svc.notify("USR-1", "ORD-1", NotificationEvent.DELIVERED));
    }

    @Test
    void failingChannel_allFourEventsShouldBeSilentlyHandled() {
        channel.setFailing(true);

        for (NotificationEvent event : NotificationEvent.values()) {
            assertDoesNotThrow(() -> service.notify("USR-1", "ORD-1", event));
        }
    }

    // ── notifyUser backward compat ────────────────────────────────────────────

    @Test
    void notifyUser_shouldWorkForExistingCallers() {
        // DefaultOrderService calls this directly — must still work
        assertDoesNotThrow(() -> service.notifyUser("USR-1", "Order confirmed: ORD-1"));
        assertEquals(1, channel.getDeliveredMessages().size());
    }
}
