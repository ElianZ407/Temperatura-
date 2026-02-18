package com.example.temperatura.data

data class TemperatureResponse(
    val main: Main
)

data class Main(
    val temp: Float
)