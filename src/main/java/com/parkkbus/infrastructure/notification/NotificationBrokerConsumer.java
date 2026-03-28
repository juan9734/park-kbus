package com.parkkbus.infrastructure.notification;

import com.parkkbus.infrastructure.messaging.IntegrationEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.runtime", name = "role", havingValue = "notification")
public class NotificationBrokerConsumer {

    private final NotificationService notificationService;

    public NotificationBrokerConsumer(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @Async
    @RabbitListener(queues = "${app.messaging.queue}")
    public void consumeFromBroker(IntegrationEvent event) {
        String message = switch (event.eventType()) {
            case "VehicleEnteredEvent" -> "Vehiculo " + event.placa() + " registrado en parqueadero.";
            case "VehicleExitedEvent" -> "Vehiculo " + event.placa() + " finalizo con total " + event.total() + ".";
            default -> "Evento no identificado para la placa " + event.placa();
        };

        notificationService.send("EMAIL", "operaciones@parkkbus.local", message);
    }
}
