package com.parkkbus.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JpaTicketRepository extends JpaRepository<TicketEntity, Long> {
    Optional<TicketEntity> findByPlaca(String placa);
    Optional<TicketEntity> findFirstByPlacaAndFechaSalidaIsNullOrderByFechaIngresoDesc(String placa);
}