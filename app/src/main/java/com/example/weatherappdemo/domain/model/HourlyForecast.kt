package com.example.weatherappdemo.domain.model

import java.time.LocalDateTime

/** A single point in the next-24-hours hourly strip on the Today screen. */
data class HourlyForecast(
    val time: LocalDateTime,
    val temperature: Int,
    val condition: WeatherCondition,
)
