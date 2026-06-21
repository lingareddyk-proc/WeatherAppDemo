package com.example.weatherappdemo.domain.model

import java.time.LocalDate

/** A single day in the 7-day forecast list. */
data class DailyForecast(
    val date: LocalDate,
    val maxTemp: Int,
    val minTemp: Int,
    val condition: WeatherCondition,
)
