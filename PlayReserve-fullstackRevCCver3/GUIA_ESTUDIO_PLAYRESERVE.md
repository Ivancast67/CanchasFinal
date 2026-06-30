# Guia rapida para estudiar PlayReserve

## 1. Que es el proyecto
PlayReserve es una aplicacion Android para reservar canchas deportivas. La app permite iniciar sesion, ver canchas disponibles, crear una reserva, simular un pago y revisar un panel administrativo basico.

## 2. Lo que pide el profesor
Orientacion: si el proyecto tiene API REST, se debe mostrar Swagger como documentacion del servicio. Si no tiene API REST, se debe mostrar Room.

Este proyecto tiene las dos cosas:

- API REST en el backend Spring Boot.
- Room en la app Android para persistencia local.

Por eso, en la exposicion conviene mostrar primero Swagger y despues Room como complemento.

## 3. Backend: API REST con Spring Boot
Carpeta: `backend`

Clases principales:

- `PlayReserveApplication.java`: arranca el servidor Spring Boot y carga canchas de ejemplo.
- `CanchaController.java`: expone el endpoint `GET /api/canchas`.
- `ReservaController.java`: expone los endpoints `GET /api/reservas` y `POST /api/reservas`.
- `Cancha.java`: entidad JPA de cancha.
- `Reserva.java`: entidad JPA de reserva.
- `CanchaRepository.java` y `ReservaRepository.java`: usan JpaRepository para consultar y guardar datos.

Endpoints para mostrar:

- `GET http://localhost:8080/api/canchas`
- `GET http://localhost:8080/api/reservas`
- `POST http://localhost:8080/api/reservas`

## 4. Swagger agregado
Se agrego Swagger/OpenAPI con Springdoc.

Archivos modificados/agregados:

- `backend/pom.xml`: dependencia `springdoc-openapi-starter-webmvc-ui`.
- `backend/src/main/java/com/example/playreserve/config/OpenApiConfig.java`: configuracion de titulo, version y servidor.
- `backend/src/main/resources/application.properties`: rutas de Swagger y OpenAPI.

Rutas que se deben mostrar al profesor:

- Swagger visual: `http://localhost:8080/swagger-ui.html`
- JSON OpenAPI: `http://localhost:8080/v3/api-docs`

## 5. Android: arquitectura usada
Carpeta: `PlayReserve-main`

La app esta organizada con una arquitectura tipo MVVM:

- Pantallas Compose: `LoginScreen`, `HomeScreen`, `CanchasScreen`, `ReservaScreen`, `PagoScreen`, `AdminScreen`.
- ViewModels: manejan el estado y la logica de cada pantalla.
- Repository: `PlayReserveRepository`, intermediario entre ViewModel, API REST y Room.
- Remote/API: `ApiService` y `RetrofitInstance`.
- Local/Room: `AppDatabase`, `ReservaDao`, `ReservaEntity`.

## 6. Room en el proyecto
Room aparece en:

- `ReservaEntity.kt`: representa la tabla local `reservas`.
- `ReservaDao.kt`: define operaciones SQL con anotaciones.
- `AppDatabase.kt`: une la entidad y el DAO.
- `Graph.kt`: crea la base local `playreserve.db`.
- `PlayReserveRepository.kt`: guarda reservas localmente despues de crearlas en la API.
- `AdminViewModel.kt`: lee reservas locales para mostrar el conteo en el panel admin.

## 7. Flujo principal de datos
1. El usuario entra a la app.
2. Entra al listado de canchas.
3. `CanchasViewModel` pide canchas al `PlayReserveRepository`.
4. El repositorio llama a Retrofit.
5. Retrofit consume `GET /api/canchas` del backend.
6. El usuario crea una reserva.
7. `ReservaViewModel` manda la reserva al repositorio.
8. El repositorio hace `POST /api/reservas`.
9. Si el backend responde bien, tambien guarda la reserva en Room.
10. El panel admin lee Room y muestra cuantas reservas hay guardadas en el dispositivo.

## 8. Mejora agregada en Android
Antes, al seleccionar una cancha desde la lista, la pantalla de reserva usaba un nombre generico: `Cancha PlayReserve`.

Se ajusto la navegacion para enviar el nombre real de la cancha seleccionada a `ReservaScreen`. Ahora la reserva se crea con la cancha que el usuario eligio.

Archivos modificados:

- `AppNavigation.kt`
- `ReservaScreen.kt`

## 9. Como correr el backend
1. Abrir la carpeta `backend`.
2. Crear una base de datos PostgreSQL llamada `playreserve`.
3. Revisar usuario y contrasena en `application.properties`.
4. Ejecutar:

```bash
mvn spring-boot:run
```

5. Probar Swagger en:

```text
http://localhost:8080/swagger-ui.html
```

## 10. Como correr Android
1. Abrir `PlayReserve-main` en Android Studio.
2. Ejecutar el backend primero.
3. Correr la app en emulador.
4. La app usa esta URL:

```text
http://10.0.2.2:8080/
```

`10.0.2.2` es la forma en que el emulador Android accede al localhost de la computadora.

## 11. Que decir en la exposicion
Nuestro proyecto PlayReserve usa una arquitectura MVVM. La interfaz esta hecha con Jetpack Compose, los ViewModel manejan el estado de las pantallas, el Repository centraliza el acceso a datos y la capa de datos se divide en dos partes: Retrofit para consumir la API REST y Room para guardar reservas localmente. Como el proyecto tiene API REST, agregamos Swagger para documentar y probar los endpoints del backend. Tambien usamos Room para demostrar persistencia local en el dispositivo, especialmente en el panel administrador, donde se cuentan las reservas guardadas.

## 12. Cosas que todavia se podrian mejorar
- Agregar validacion para evitar reservar la misma cancha en la misma fecha y horario.
- Agregar login real conectado a backend.
- Agregar CRUD completo de canchas para administrador.
- Guardar tambien pagos en backend o Room.
- Mejorar formato de fecha y hora con selectores visuales.
- Agregar manejo de modo offline mas completo.
