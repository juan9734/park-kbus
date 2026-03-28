package com.parkkbus.infrastructure.rest;

import com.parkkbus.infrastructure.notification.NotificationMessage;
import com.parkkbus.infrastructure.notification.NotificationService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Validated
@ConditionalOnProperty(prefix = "app.runtime", name = "role", havingValue = "notification")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @PostMapping
    public ResponseEntity<NotificationMessage> send(@RequestBody NotificationRequest request) {
        NotificationMessage message = notificationService.send(
                request.channel(),
                request.recipient(),
                request.message());
        return ResponseEntity.ok(message);
    }

    public record NotificationRequest(
            @NotBlank String channel,
            @NotBlank String recipient,
            @NotBlank String message) {
    }
}
