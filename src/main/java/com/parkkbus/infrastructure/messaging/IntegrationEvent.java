package com.parkkbus.infrastructure.messaging;

import java.time.LocalDateTime;
import java.io.Serializable;

public record IntegrationEvent(
        String eventType,
        Long ticketId,
        String placa,
        Double total,
        LocalDateTime occurredAt
) implements Serializable {
}
