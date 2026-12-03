package com.example.hotelcatalog.data.remote
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
data class ReservaRemota(val id: String? = null, val usuarioId: String, val habitacionId: Int, val nombreHuesped: String, val fechaEntrada: String, val fechaSalida: String, val estado: String)
interface ReservasApi {
    @GET("reservas") suspend fun listar(@Query("usuarioId") usuario: String): List<ReservaRemota>
    @POST("reservas") suspend fun crear(@Body reserva: ReservaRemota): ReservaRemota
    @PUT("reservas/{id}") suspend fun editar(@Path("id") id: String, @Body reserva: ReservaRemota): ReservaRemota
    @DELETE("reservas/{id}") suspend fun eliminar(@Path("id") id: String): retrofit2.Response<Unit>
}
object ApiHotel {
    val reservas: ReservasApi by lazy { Retrofit.Builder().baseUrl("https://6b10c77c1d9340df4e95f7ba.mockapi.io/api/v1/").addConverterFactory(GsonConverterFactory.create()).build().create(ReservasApi::class.java) }
}
