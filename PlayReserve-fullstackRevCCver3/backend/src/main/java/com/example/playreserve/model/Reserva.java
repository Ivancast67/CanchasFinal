package com.example.playreserve.model;

import jakarta.persistence.*;

@Entity
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombreCancha;
    private String fecha;
    private String horario;

    private String estado = "ACTIVA";

    public Reserva() {
    }

    public Reserva(String nombreCancha, String fecha, String horario) {
        this.nombreCancha = nombreCancha;
        this.fecha = fecha;
        this.horario = horario;
        this.estado = "ACTIVA";
    }

    public Long getId() {
        return id;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public void setNombreCancha(String nombreCancha) {
        this.nombreCancha = nombreCancha;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;

    }
}