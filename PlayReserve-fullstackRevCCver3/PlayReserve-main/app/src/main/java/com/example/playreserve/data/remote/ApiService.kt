package com.example.playreserve.data.remote



import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.Path
import com.example.playreserve.Cancha
import com.example.playreserve.data.Reserva
import com.example.playreserve.data.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * CONTRATO DE LA API (Retrofit)
 * Para los estudiantes: aqui describimos QUE endpoints tiene el backend.
 * Retrofit lee estas anotaciones y crea solo el codigo que hace las llamadas HTTP.
 * Las funciones son 'suspend' porque la red se ejecuta en segundo plano (corrutinas).
 */


interface ApiService {

    @GET("api/canchas")
    suspend fun obtenerCanchas(): List<Cancha>

    @POST("api/canchas")
    suspend fun crearCancha(@Body cancha: Cancha): Cancha

    @PUT("api/reservas/{id}/cancelar")
    suspend fun cancelarReserva(@Path("id") id: Long): Reserva

    @PUT("api/canchas/{id}")
    suspend fun actualizarCancha(
        @Path("id") id: Long,
        @Body cancha: Cancha
    ): Cancha

    @DELETE("api/canchas/{id}")
    suspend fun eliminarCancha(@Path("id") id: Long)

    @GET("api/reservas")
    suspend fun obtenerReservas(): List<Reserva>

    @POST("api/reservas")
    suspend fun crearReserva(@Body reserva: Reserva): Reserva

    @DELETE("api/reservas/{id}")
    suspend fun eliminarReserva(@Path("id") id: Long)

    @POST("api/usuarios/login")
    suspend fun login(@Body usuario: Usuario): Usuario

    @POST("api/usuarios/registro")
    suspend fun registrarUsuario(@Body usuario: Usuario): Usuario
}