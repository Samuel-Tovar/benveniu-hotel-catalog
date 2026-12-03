package com.example.hotelcatalog.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class ClimaActual(
    @SerializedName("temperature_2m") val temperatura: Double?,
    @SerializedName("weather_code") val codigo: Int?
)
data class ClimaRespuesta(val current: ClimaActual?)
interface ClimaApi {
    @GET("v1/forecast?latitude=4.81&longitude=-75.69&current=temperature_2m,weather_code&timezone=America%2FBogota")
    suspend fun consultar(): ClimaRespuesta
}
class ClimaRepository {
    private val api = Retrofit.Builder().baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create()).build().create(ClimaApi::class.java)
    suspend fun consultar() = api.consultar().current
}
