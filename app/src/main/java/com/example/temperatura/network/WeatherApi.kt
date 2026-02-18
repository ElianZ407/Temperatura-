package com.example.temperatura.network

import com.example.temperatura.BuildConfig
import com.example.temperatura.data.TemperatureResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("weather")
    suspend fun getTemperature(
        @Query("q") city: String = "Villahermosa",
        @Query("appid") appid: String = BuildConfig.OPENWEATHERMAP_API_KEY,
        @Query("units") units: String = "metric"
    ): TemperatureResponse
}