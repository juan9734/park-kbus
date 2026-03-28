package com.parkkbus.domain.model;

import java.time.LocalDateTime;
import java.time.Duration;

public class Ticket {
    private Long id;
    private String placa;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private Double precioPorMinuto;

    // Constructor
    public Ticket(String placa, LocalDateTime fechaIngreso) {
        this.id = null;
        this.placa = placa;
        this.fechaIngreso = fechaIngreso;
    }

    public Ticket(Long id, String placa, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, Double precioPorMinuto) {
        this.id = id;
        this.placa = placa;
        this.fechaIngreso = fechaIngreso;
        this.fechaSalida = fechaSalida;
        this.precioPorMinuto = precioPorMinuto;
    }

    public static Ticket crearEntrada(String placa, LocalDateTime fechaIngreso, Double precioPorMinuto) {
        Ticket ticket = new Ticket(placa, fechaIngreso);
        ticket.setPrecioPorMinuto(precioPorMinuto);
        return ticket;
    }

    // Lógica pura de Negocio (Sin bases de datos, solo matemáticas)
    public Double calcularCosto() {
        if (fechaSalida == null || precioPorMinuto == null) {
            return 0.0;
        }
        long minutos = Duration.between(fechaIngreso, fechaSalida).toMinutes();
        return minutos * precioPorMinuto;
    }

    public void registrarSalida(LocalDateTime salida) {
        if (salida == null || salida.isBefore(fechaIngreso)) {
            throw new IllegalArgumentException("La fecha de salida es invalida");
        }
        this.fechaSalida = salida;
    }

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }

    public LocalDateTime getFechaSalida() { return fechaSalida; }
    public void setFechaSalida(LocalDateTime fechaSalida) { this.fechaSalida = fechaSalida; }

    public Double getPrecioPorMinuto() { return precioPorMinuto; }
    public void setPrecioPorMinuto(Double precioPorMinuto) { this.precioPorMinuto = precioPorMinuto; }
}