package com.parkkbus.domain.event;

import java.time.LocalDateTime;

public record VehicleEnteredEvent(Long ticketId, String placa, LocalDateTime fechaIngreso, Double precioPorMinuto) {
}
