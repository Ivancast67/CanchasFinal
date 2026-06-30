package com.example.playreserve.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * CONFIGURACION DE SWAGGER / OPENAPI
 * Permite que el profesor vea la documentacion del servicio REST en:
 * http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI playReserveOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("PlayReserve API REST")
                        .version("1.0.0")
                        .description("Documentacion de servicios REST para consultar canchas y gestionar reservas." )
                        .contact(new Contact().name("Equipo PlayReserve")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Servidor local Spring Boot")
                ));
    }
}
