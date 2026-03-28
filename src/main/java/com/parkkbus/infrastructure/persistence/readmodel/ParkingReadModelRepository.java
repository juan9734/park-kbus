package com.parkkbus.infrastructure.persistence.readmodel;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ParkingReadModelRepository extends JpaRepository<ParkingReadModelEntity, Long> {
    List<ParkingReadModelEntity> findByEstado(String estado);

    List<ParkingReadModelEntity> findByPlacaOrderByFechaIngresoDesc(String placa);

    Optional<ParkingReadModelEntity> findTopByTicketIdOrderByIdDesc(Long ticketId);
}
