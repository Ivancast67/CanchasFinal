package com.example.playreserve.repository;

import com.example.playreserve.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * REPOSITORIO de Reserva (mismo concepto que CanchaRepository).
 */
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    boolean existsByNombreCanchaAndFechaAndHorarioAndEstado(
            String nombreCancha,
            String fecha,
            String horario,
            String estado
    );
}