package com.parkkbus.application.service;

import com.parkkbus.domain.model.Ticket;
import com.parkkbus.domain.repository.TicketRepository;
import java.time.LocalDateTime;

public class ParkingService {

    private final TicketRepository ticketRepository;

    // Constructor (Inyección de dependencias manual por ahora)
    public ParkingService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    public Ticket registrarEntrada(String placa) {
        // Regla de negocio: Creamos el ticket con la hora actual
        Ticket nuevoTicket = new Ticket(placa, LocalDateTime.now());

        // ASIGNAMOS EL PRECIO AQUÍ (Regla de negocio)
        nuevoTicket.setPrecioPorMinuto(100.0);

        // Lo mandamos a guardar a través del puerto (sin saber qué DB es)
        return ticketRepository.guardar(nuevoTicket);
    }
}