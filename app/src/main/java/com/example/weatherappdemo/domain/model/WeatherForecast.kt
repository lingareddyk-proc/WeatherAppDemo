package com.example.weatherappdemo.domain.model

/** Everything a single Open-Meteo forecast call returns, mapped to domain types. */
data class WeatherForecast(
    val current: CurrentWeather,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
)
