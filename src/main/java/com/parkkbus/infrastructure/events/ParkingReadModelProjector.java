package com.parkkbus.infrastructure.events;

import com.parkkbus.domain.event.VehicleEnteredEvent;
import com.parkkbus.domain.event.VehicleExitedEvent;
import com.parkkbus.infrastructure.persistence.readmodel.ParkingReadModelEntity;
import com.parkkbus.infrastructure.persistence.readmodel.ParkingReadModelRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class ParkingReadModelProjector {

    private final ParkingReadModelRepository readModelRepository;

    public ParkingReadModelProjector(ParkingReadModelRepository readModelRepository) {
        this.readModelRepository = readModelRepository;
    }

    @Async
    @TransactionalEventListener
    public void onVehicleEntered(VehicleEnteredEvent event) {
        ParkingReadModelEntity read = new ParkingReadModelEntity();
        read.setTicketId(event.ticketId());
        read.setPlaca(event.placa());
        read.setEstado("ACTIVO");
        read.setFechaIngreso(event.fechaIngreso());
        read.setTotalCobrado(null);
        readModelRepository.save(read);
    }

    @Async
    @TransactionalEventListener
    public void onVehicleExited(VehicleExitedEvent event) {
        ParkingReadModelEntity read = readModelRepository.findTopByTicketIdOrderByIdDesc(event.ticketId())
                .orElseGet(ParkingReadModelEntity::new);

        read.setTicketId(event.ticketId());
        read.setPlaca(event.placa());
        read.setEstado("FINALIZADO");
        read.setFechaIngreso(event.fechaIngreso());
        read.setFechaSalida(event.fechaSalida());
        read.setTotalCobrado(event.totalCobrado());
        readModelRepository.save(read);
    }
}
