package com.parkkbus.infrastructure.notification;

import java.time.LocalDateTime;

public record NotificationMessage(String channel, String recipient, String message, LocalDateTime sentAt) {
}
