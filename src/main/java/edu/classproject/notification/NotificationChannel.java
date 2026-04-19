package edu.classproject.notification;

/**
 * Pluggable delivery channel. Must not throw — return false on failure
 * so the core order flow is never disrupted.
 */
public interface NotificationChannel {
    boolean deliver(String userId, String message);
}
