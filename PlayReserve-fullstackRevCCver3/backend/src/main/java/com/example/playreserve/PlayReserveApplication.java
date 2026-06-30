package com.example.playreserve;

import com.example.playreserve.model.Cancha;
import com.example.playreserve.repository.CanchaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * CLASE PRINCIPAL del backend.
 * Para los estudiantes: el metodo main() arranca todo el servidor Spring Boot.
 * El "sembrador" (CommandLineRunner) carga unas canchas de ejemplo la primera
 * vez, solo si la tabla esta vacia (asi no se duplican en cada arranque).
 */
@SpringBootApplication
public class PlayReserveApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlayReserveApplication.class, args);
    }

    @Bean
    public CommandLineRunner sembrarCanchas(CanchaRepository canchaRepository) {
        return args -> {
            if (canchaRepository.count() == 0) {
                canchaRepository.save(new Cancha(
                        "Cancha Futbol 5 - La Bombonera",
                        "Fútbol 5",
                        1200.0,
                        "DISPONIBLE"
                ));

                canchaRepository.save(new Cancha(
                        "Cancha Futbol 7 - Camp Nou",
                        "Fútbol 7",
                        1800.0,
                        "MANTENIMIENTO"
                ));

                canchaRepository.save(new Cancha(
                        "Cancha Basquetbol - Madison Square",
                        "Basquetbol",
                        900.0,
                        "OCUPADA"
                ));

            }
        };
    }
}
