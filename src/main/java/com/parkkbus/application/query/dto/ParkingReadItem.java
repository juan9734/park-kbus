package com.parkkbus.application.query.dto;

import java.time.LocalDateTime;

public record ParkingReadItem(
        Long ticketId,
        String placa,
        String estado,
        LocalDateTime fechaIngreso,
        LocalDateTime fechaSalida,
        Double totalCobrado
) {
}
