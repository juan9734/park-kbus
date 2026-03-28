package com.parkkbus.infrastructure.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class DefaultNotificationService implements NotificationService {

    private static final Logger log = LoggerFactory.getLogger(DefaultNotificationService.class);

    @Override
    public NotificationMessage send(String channel, String recipient, String message) {
        NotificationMessage notification = new NotificationMessage(channel, recipient, message, LocalDateTime.now());
        log.info("Notificacion enviada [{}] a {}: {}", channel, recipient, message);
        return notification;
    }
}
