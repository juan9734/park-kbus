package com.parkkbus.infrastructure.rest;

import com.parkkbus.application.command.ParkingCommandService;
import com.parkkbus.application.query.ParkingQueryService;
import com.parkkbus.application.query.dto.ParkingReadItem;
import com.parkkbus.domain.model.Ticket;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parking")
@Validated
public class ParkingController {

    private final ParkingCommandService parkingCommandService;
    private final ParkingQueryService parkingQueryService;

    public ParkingController(ParkingCommandService parkingCommandService, ParkingQueryService parkingQueryService) {
        this.parkingCommandService = parkingCommandService;
        this.parkingQueryService = parkingQueryService;
    }

    @PostMapping("/entrada")
    public ResponseEntity<Ticket> registrarEntrada(@RequestParam @NotBlank String placa) {
        Ticket ticket = parkingCommandService.registrarEntrada(placa);
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/salida")
    public ResponseEntity<Ticket> registrarSalida(@RequestParam @NotBlank String placa) {
        Ticket ticket = parkingCommandService.registrarSalida(placa);
        return ResponseEntity.ok(ticket);
    }

    @GetMapping("/reportes/activos")
    public ResponseEntity<List<ParkingReadItem>> listarActivos() {
        return ResponseEntity.ok(parkingQueryService.listarActivos());
    }

    @GetMapping("/reportes/historial")
    public ResponseEntity<List<ParkingReadItem>> historial(@RequestParam @NotBlank String placa) {
        return ResponseEntity.ok(parkingQueryService.historialPorPlaca(placa));
    }
}