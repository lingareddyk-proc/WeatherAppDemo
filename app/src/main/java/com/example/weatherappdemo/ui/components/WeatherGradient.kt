package com.example.weatherappdemo.ui.components

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.weatherappdemo.domain.model.WeatherCondition

/**
 * A vertical gradient matching the weather condition (and day/night), used as the
 * full-bleed background of the Today and 7-Day screens.
 */
fun gradientFor(condition: WeatherCondition, isDay: Boolean): Brush {
    val colors = when (condition) {
        WeatherCondition.CLEAR ->
            if (isDay) listOf(0xFF4A90E2, 0xFF62B4F0, 0xFFFFE29F)
            else listOf(0xFF0F2027, 0xFF203A43, 0xFF2C5364)

        WeatherCondition.PARTLY_CLOUDY ->
            if (isDay) listOf(0xFF5B86E5, 0xFF7CA0DA, 0xFF9FB8D8)
            else listOf(0xFF1B2735, 0xFF2C3E50, 0xFF3A4A60)

        WeatherCondition.CLOUDY, WeatherCondition.FOG ->
            listOf(0xFF616E88, 0xFF7C879C, 0xFF9AA7BD)

        WeatherCondition.DRIZZLE, WeatherCondition.RAIN, WeatherCondition.SHOWERS ->
            listOf(0xFF2C3E50, 0xFF3A6073, 0xFF4CA1AF)

        WeatherCondition.SNOW ->
            listOf(0xFF83A4D4, 0xFF9DBBE0, 0xFFB6FBFF)

        WeatherCondition.THUNDERSTORM ->
            listOf(0xFF232526, 0xFF414345, 0xFF5B2C6F)
    }.map { Color(it) }

    return Brush.verticalGradient(colors)
}
