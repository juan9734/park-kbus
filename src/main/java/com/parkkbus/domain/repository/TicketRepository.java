package com.parkkbus.domain.repository;

import com.parkkbus.domain.model.Ticket;
import java.util.Optional;

public interface TicketRepository {
    Ticket guardar(Ticket ticket);
    Optional<Ticket> buscarPorPlaca(String placa);
    Optional<Ticket> buscarActivoPorPlaca(String placa);
}