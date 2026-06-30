package com.example.playreserve.controller;

import com.example.playreserve.model.Usuario;
import com.example.playreserve.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registrarUsuario(@RequestBody Usuario usuario) {

        if (usuarioRepository.existsByCorreo(usuario.getCorreo())) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Ya existe una cuenta con este correo.");
        }

        if (usuario.getRol() == null || usuario.getRol().isBlank()) {
            usuario.setRol("CLIENTE");
        }

        Usuario nuevoUsuario = usuarioRepository.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevoUsuario);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario usuario) {

        Usuario usuarioEncontrado = usuarioRepository
                .findByCorreo(usuario.getCorreo())
                .orElse(null);

        if (usuarioEncontrado == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Correo no registrado.");
        }

        if (!usuarioEncontrado.getPassword().equals(usuario.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Contraseña incorrecta.");
        }

        return ResponseEntity.ok(usuarioEncontrado);
    }
}