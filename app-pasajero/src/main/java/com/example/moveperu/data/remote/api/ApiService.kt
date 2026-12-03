package com.example.moveperu.data.remote.api

import com.example.moveperu.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): Response<LoginResponseDto>

    @GET("usuarios")
    suspend fun obtenerUsuarios(): Response<List<UsuarioDto>>

    @GET("viajes")
    suspend fun obtenerViajes(): Response<List<ViajeDto>>

    @POST("viajes")
    suspend fun crearViaje(@Body viaje: ViajeDto): Response<ViajeDto>

    @PUT("viajes/{id}")
    suspend fun actualizarViaje(@Path("id") id: String, @Body viaje: ViajeDto): Response<ViajeDto>

    @GET("calificaciones")
    suspend fun obtenerCalificaciones(): Response<List<CalificacionDto>>

    @POST("calificaciones")
    suspend fun crearCalificacion(@Body calificacion: CalificacionDto): Response<CalificacionDto>

    @GET("pagos")
    suspend fun obtenerPagos(): Response<List<PagoDto>>

    @POST("banco-andino/cobrar")
    suspend fun cobrarViajeBancoAndino(@Body request: CobrarViajeRequestDto): Response<CobrarViajeResponseDto>

    @GET("alertas")
    suspend fun obtenerAlertas(): Response<List<AlertaEmergenciaDto>>

    @POST("alertas")
    suspend fun emitirAlertaEmergencia(@Body alerta: AlertaEmergenciaDto): Response<AlertaEmergenciaDto>
}
