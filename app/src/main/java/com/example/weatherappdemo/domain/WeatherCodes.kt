package com.example.weatherappdemo.domain

import com.example.weatherappdemo.domain.model.WeatherCondition

/**
 * Maps an Open-Meteo WMO weather code to a [WeatherCondition].
 * See https://open-meteo.com/en/docs for the code table.
 */
fun Int.toWeatherCondition(): WeatherCondition = when (this) {
    0 -> WeatherCondition.CLEAR
    1, 2 -> WeatherCondition.PARTLY_CLOUDY
    3 -> WeatherCondition.CLOUDY
    45, 48 -> WeatherCondition.FOG
    51, 53, 55, 56, 57 -> WeatherCondition.DRIZZLE
    61, 63, 65, 66, 67 -> WeatherCondition.RAIN
    71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
    80, 81, 82 -> WeatherCondition.SHOWERS
    95, 96, 99 -> WeatherCondition.THUNDERSTORM
    else -> WeatherCondition.CLOUDY
}
