package com.parkkbus;

import com.parkkbus.application.command.ParkingCommandService;
import com.parkkbus.application.port.out.DomainEventPublisher;
import com.parkkbus.domain.model.Ticket;
import com.parkkbus.domain.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ParkingCommandServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private DomainEventPublisher eventPublisher;

    @InjectMocks
    private ParkingCommandService parkingCommandService;

    @Test
    void deberiaRegistrarEntradaYPublicarEvento() {
        when(ticketRepository.guardar(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket ticket = invocation.getArgument(0);
            ticket.setId(10L);
            return ticket;
        });

        Ticket result = parkingCommandService.registrarEntrada("ABC-123");

        assertNotNull(result.getId());
        assertEquals("ABC-123", result.getPlaca());
        assertEquals(100.0, result.getPrecioPorMinuto());
        verify(eventPublisher, times(1)).publish(any());
    }

    @Test
    void deberiaRegistrarSalidaYCalcularCosto() {
        Ticket activo = Ticket.crearEntrada("XYZ-999", LocalDateTime.now().minusMinutes(90), 100.0);
        activo.setId(20L);

        when(ticketRepository.buscarActivoPorPlaca("XYZ-999")).thenReturn(Optional.of(activo));
        when(ticketRepository.guardar(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket result = parkingCommandService.registrarSalida("XYZ-999");

        assertNotNull(result.getFechaSalida());
        assertEquals(9000.0, result.calcularCosto());

        ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher, times(1)).publish(eventCaptor.capture());
        assertNotNull(eventCaptor.getValue());
    }
}
