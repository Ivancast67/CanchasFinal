package com.example.playreserve.model;

import jakarta.persistence.*;

@Entity
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    private String tipo;

    private Double precioPorHora;

    private String estado; // DISPONIBLE, MANTENIMIENTO, OCUPADA

    public Cancha() {
    }

    public Cancha(String nombre, String tipo, Double precioPorHora, String estado) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.precioPorHora = precioPorHora;
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getTipo() {
        return tipo;
    }

    public Double getPrecioPorHora() {
        return precioPorHora;
    }

    public String getEstado() {
        return estado;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setPrecioPorHora(Double precioPorHora) {
        this.precioPorHora = precioPorHora;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}