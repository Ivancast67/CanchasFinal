package com.example.playreserve.repository;

import com.example.playreserve.model.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * REPOSITORIO de Cancha.
 * Para los estudiantes: al extender JpaRepository ya tenemos GRATIS metodos como
 * findAll(), save(), findById(), count()... sin escribir SQL.
 */
public interface CanchaRepository extends JpaRepository<Cancha, Integer> {
}
