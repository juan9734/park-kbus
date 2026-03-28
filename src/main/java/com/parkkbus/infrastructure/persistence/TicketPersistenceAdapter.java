package com.parkkbus.infrastructure.persistence;

import com.parkkbus.domain.model.Ticket;
import com.parkkbus.domain.repository.TicketRepository;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
public class TicketPersistenceAdapter implements TicketRepository {

    private final JpaTicketRepository jpaRepository;

    public TicketPersistenceAdapter(JpaTicketRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Ticket guardar(Ticket ticket) {
        TicketEntity entity = toEntity(ticket);
        TicketEntity guardado = jpaRepository.save(entity);
        return toDomain(guardado);
    }

    @Override
    public Optional<Ticket> buscarPorPlaca(String placa) {
        return jpaRepository.findByPlaca(placa)
                .map(this::toDomain);
    }

    @Override
    public Optional<Ticket> buscarActivoPorPlaca(String placa) {
        return jpaRepository.findFirstByPlacaAndFechaSalidaIsNullOrderByFechaIngresoDesc(placa)
                .map(this::toDomain);
    }

    private TicketEntity toEntity(Ticket ticket) {
        TicketEntity entity = new TicketEntity();
        entity.setId(ticket.getId());
        entity.setPlaca(ticket.getPlaca());
        entity.setFechaIngreso(ticket.getFechaIngreso());
        entity.setFechaSalida(ticket.getFechaSalida());
        entity.setPrecioPorMinuto(ticket.getPrecioPorMinuto());
        return entity;
    }

    private Ticket toDomain(TicketEntity entity) {
        return new Ticket(
                entity.getId(),
                entity.getPlaca(),
                entity.getFechaIngreso(),
                entity.getFechaSalida(),
                entity.getPrecioPorMinuto()
        );
    }
}