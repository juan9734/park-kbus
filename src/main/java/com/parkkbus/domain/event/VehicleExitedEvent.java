package com.parkkbus.domain.event;

import java.time.LocalDateTime;

public record VehicleExitedEvent(Long ticketId, String placa, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, Double totalCobrado) {
}
