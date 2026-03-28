package com.parkkbus.infrastructure.notification;

import com.parkkbus.infrastructure.messaging.IntegrationEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.messaging", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NotificationIntegrationConsumer {

    private final NotificationService notificationService;

    public NotificationIntegrationConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Async
    @EventListener
    public void consume(IntegrationEvent event) {
        String message = switch (event.eventType()) {
            case "VehicleEnteredEvent" -> "Vehiculo " + event.placa() + " registrado en parqueadero.";
            case "VehicleExitedEvent" -> "Vehiculo " + event.placa() + " finalizo con total " + event.total() + ".";
            default -> "Evento no identificado para la placa " + event.placa();
        };

        notificationService.send("EMAIL", "operaciones@parkkbus.local", message);
    }
}
