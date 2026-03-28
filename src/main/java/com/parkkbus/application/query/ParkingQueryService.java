package com.parkkbus.application.query;

import com.parkkbus.application.query.dto.ParkingReadItem;
import com.parkkbus.infrastructure.persistence.readmodel.ParkingReadModelRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParkingQueryService {

    private final ParkingReadModelRepository readModelRepository;

    public ParkingQueryService(ParkingReadModelRepository readModelRepository) {
        this.readModelRepository = readModelRepository;
    }

    public List<ParkingReadItem> listarActivos() {
        return readModelRepository.findByEstado("ACTIVO")
                .stream()
                .map(entity -> new ParkingReadItem(
                        entity.getTicketId(),
                        entity.getPlaca(),
                        entity.getEstado(),
                        entity.getFechaIngreso(),
                        entity.getFechaSalida(),
                        entity.getTotalCobrado()
                ))
                .collect(Collectors.toList());
    }

    public List<ParkingReadItem> historialPorPlaca(String placa) {
        return readModelRepository.findByPlacaOrderByFechaIngresoDesc(placa)
                .stream()
                .map(entity -> new ParkingReadItem(
                        entity.getTicketId(),
                        entity.getPlaca(),
                        entity.getEstado(),
                        entity.getFechaIngreso(),
                        entity.getFechaSalida(),
                        entity.getTotalCobrado()
                ))
                .collect(Collectors.toList());
    }
}
