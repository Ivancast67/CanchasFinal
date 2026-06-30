package com.example.playreserve.controller;

import com.example.playreserve.model.Reserva;
import com.example.playreserve.repository.ReservaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLADOR de Reservas:
 * permite listar, crear y cancelar reservas.
 */
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaRepository reservaRepository;

    public ReservaController(ReservaRepository reservaRepository) {
        this.reservaRepository = reservaRepository;
    }

    @GetMapping
    public List<Reserva> listarReservas() {
        return reservaRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> crearReserva(@RequestBody Reserva reserva) {
        boolean existeReservaActiva = reservaRepository
                .existsByNombreCanchaAndFechaAndHorarioAndEstado(
                        reserva.getNombreCancha(),
                        reserva.getFecha(),
                        reserva.getHorario(),
                        "ACTIVA"
                );

        if (existeReservaActiva) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Ya existe una reserva activa para esta cancha en esa fecha y horario.");
        }

        reserva.setEstado("ACTIVA");

        Reserva nuevaReserva = reservaRepository.save(reserva);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaReserva);
    }

    @PutMapping("/{id}/cancelar")
    public ResponseEntity<?> cancelarReserva(@PathVariable Long id) {
        return reservaRepository.findById(id)
                .map(reserva -> {
                    reserva.setEstado("CANCELADA");
                    Reserva reservaCancelada = reservaRepository.save(reserva);
                    return ResponseEntity.ok(reservaCancelada);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}