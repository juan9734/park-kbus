package com.parkkbus.infrastructure.messaging;

import com.parkkbus.domain.event.VehicleEnteredEvent;
import com.parkkbus.domain.event.VehicleExitedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class IntegrationEventBridge {

    private final IntegrationEventPublisher integrationEventPublisher;

    public IntegrationEventBridge(IntegrationEventPublisher integrationEventPublisher) {
        this.integrationEventPublisher = integrationEventPublisher;
    }

    @EventListener
    public void onVehicleEntered(VehicleEnteredEvent event) {
        integrationEventPublisher.publish(new IntegrationEvent(
                "VehicleEnteredEvent",
                event.ticketId(),
                event.placa(),
                null,
                LocalDateTime.now()
        ));
    }

    @EventListener
    public void onVehicleExited(VehicleExitedEvent event) {
        integrationEventPublisher.publish(new IntegrationEvent(
                "VehicleExitedEvent",
                event.ticketId(),
                event.placa(),
                event.totalCobrado(),
                LocalDateTime.now()
        ));
    }
}
