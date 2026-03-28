package com.parkkbus.application.command;

import com.parkkbus.application.port.out.DomainEventPublisher;
import com.parkkbus.domain.event.VehicleEnteredEvent;
import com.parkkbus.domain.event.VehicleExitedEvent;
import com.parkkbus.domain.model.Ticket;
import com.parkkbus.domain.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ParkingCommandService {

    private static final double TARIFA_POR_MINUTO = 100.0;

    private final TicketRepository ticketRepository;
    private final DomainEventPublisher eventPublisher;

    public ParkingCommandService(TicketRepository ticketRepository, DomainEventPublisher eventPublisher) {
        this.ticketRepository = ticketRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Ticket registrarEntrada(String placa) {
        Ticket ticket = Ticket.crearEntrada(placa, LocalDateTime.now(), TARIFA_POR_MINUTO);
        Ticket guardado = ticketRepository.guardar(ticket);

        eventPublisher.publish(new VehicleEnteredEvent(
                guardado.getId(),
                guardado.getPlaca(),
                guardado.getFechaIngreso(),
                guardado.getPrecioPorMinuto()
        ));

        return guardado;
    }

    @Transactional
    public Ticket registrarSalida(String placa) {
        Ticket ticket = ticketRepository.buscarActivoPorPlaca(placa)
                .orElseThrow(() -> new IllegalArgumentException("No hay ticket activo para la placa: " + placa));

        ticket.registrarSalida(LocalDateTime.now());
        Ticket actualizado = ticketRepository.guardar(ticket);

        eventPublisher.publish(new VehicleExitedEvent(
                actualizado.getId(),
                actualizado.getPlaca(),
                actualizado.getFechaIngreso(),
                actualizado.getFechaSalida(),
                actualizado.calcularCosto()
        ));

        return actualizado;
    }
}
