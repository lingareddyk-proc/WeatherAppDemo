package com.example.weatherappdemo.domain.model

/** Current conditions for the selected location. */
data class CurrentWeather(
    val temperature: Int,
    val apparentTemperature: Int,
    val humidity: Int,
    val windSpeed: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
)
