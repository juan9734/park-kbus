package com.parkkbus;

import com.parkkbus.domain.model.Ticket;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TicketTest {

    @Test
    public void deberiaCalcularCostoDeDosHoras() {
        LocalDateTime entrada = LocalDateTime.of(2026, 3, 28, 10, 0);
        LocalDateTime salida = LocalDateTime.of(2026, 3, 28, 12, 0);

        Ticket ticket = new Ticket("ABC-123", entrada);
        ticket.setPrecioPorMinuto(100.0);
        ticket.setFechaSalida(salida);

        Double total = ticket.calcularCosto();
        assertEquals(12000.0, total);
    }
}