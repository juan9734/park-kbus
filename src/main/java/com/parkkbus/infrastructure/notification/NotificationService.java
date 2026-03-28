package com.parkkbus.infrastructure.notification;

public interface NotificationService {
    NotificationMessage send(String channel, String recipient, String message);
}
