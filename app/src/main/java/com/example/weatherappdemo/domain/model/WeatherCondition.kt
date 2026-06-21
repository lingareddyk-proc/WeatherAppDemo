package com.example.weatherappdemo.domain.model

/**
 * High-level weather condition derived from an Open-Meteo WMO weather code.
 * Drives the icon and the gradient background shown for a given forecast.
 */
enum class WeatherCondition(val label: String) {
    CLEAR("Clear"),
    PARTLY_CLOUDY("Partly Cloudy"),
    CLOUDY("Cloudy"),
    FOG("Fog"),
    DRIZZLE("Drizzle"),
    RAIN("Rain"),
    SNOW("Snow"),
    SHOWERS("Showers"),
    THUNDERSTORM("Thunderstorm"),
}
