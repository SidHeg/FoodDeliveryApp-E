package edu.classproject.notification;

public class ConsoleNotificationChannel implements NotificationChannel {

    @Override
    public boolean deliver(String userId, String message) {
        System.out.println("[Notification] user=" + userId + " message=" + message);
        return true;
    }
}
