package com.parkkbus.infrastructure.persistence.readmodel;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "parking_read_model")
@Getter
@Setter
public class ParkingReadModelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ticketId;

    @Column(nullable = false)
    private String placa;

    @Column(nullable = false)
    private String estado;

    @Column(nullable = false)
    private LocalDateTime fechaIngreso;

    private LocalDateTime fechaSalida;

    private Double totalCobrado;
}
