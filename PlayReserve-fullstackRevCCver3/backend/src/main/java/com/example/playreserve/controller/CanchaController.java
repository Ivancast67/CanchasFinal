package com.example.playreserve.controller;

import com.example.playreserve.model.Cancha;
import com.example.playreserve.repository.CanchaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * CONTROLADOR de Canchas:
 * permite listar, crear, actualizar y eliminar canchas.
 */
@RestController
@RequestMapping("/api/canchas")
public class CanchaController {

    private final CanchaRepository canchaRepository;

    public CanchaController(CanchaRepository canchaRepository) {
        this.canchaRepository = canchaRepository;
    }

    // GET /api/canchas -> lista todas las canchas
    @GetMapping
    public List<Cancha> listarCanchas() {
        return canchaRepository.findAll();
    }

    // POST /api/canchas -> crea una cancha nueva
    @PostMapping
    public ResponseEntity<Cancha> crearCancha(@RequestBody Cancha cancha) {
        Cancha nuevaCancha = canchaRepository.save(cancha);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCancha);
    }

    // PUT /api/canchas/{id} -> actualiza una cancha existente
    @PutMapping("/{id}")
    public ResponseEntity<?> actualizarCancha(
            @PathVariable Integer id,
            @RequestBody Cancha canchaActualizada
    ) {
        return canchaRepository.findById(id)
                .map(cancha -> {
                    cancha.setNombre(canchaActualizada.getNombre());
                    cancha.setTipo(canchaActualizada.getTipo());
                    cancha.setPrecioPorHora(canchaActualizada.getPrecioPorHora());
                    cancha.setEstado(canchaActualizada.getEstado());

                    Cancha guardada = canchaRepository.save(cancha);
                    return ResponseEntity.ok(guardada);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE /api/canchas/{id} -> elimina una cancha
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminarCancha(@PathVariable Integer id) {
        if (!canchaRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        canchaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}