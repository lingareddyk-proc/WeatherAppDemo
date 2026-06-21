package com.example.weatherappdemo.data.remote.dto

import com.example.weatherappdemo.domain.model.CurrentWeather
import com.example.weatherappdemo.domain.model.DailyForecast
import com.example.weatherappdemo.domain.model.GeoLocation
import com.example.weatherappdemo.domain.model.HourlyForecast
import com.example.weatherappdemo.domain.model.WeatherForecast
import com.example.weatherappdemo.domain.toWeatherCondition
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.math.roundToInt

/** Zips Open-Meteo's columnar arrays into domain objects. */
fun ForecastResponseDto.toDomain(): WeatherForecast {
    val cur = CurrentWeather(
        temperature = current.temperature.roundToInt(),
        apparentTemperature = current.apparentTemperature.roundToInt(),
        humidity = current.humidity,
        windSpeed = current.windSpeed,
        condition = current.weatherCode.toWeatherCondition(),
        isDay = current.isDay == 1,
    )

    val hourlyList = hourly.time.indices.take(24).map { i ->
        HourlyForecast(
            time = LocalDateTime.parse(hourly.time[i]),
            temperature = hourly.temperature[i].roundToInt(),
            condition = hourly.weatherCode[i].toWeatherCondition(),
        )
    }

    val dailyList = daily.time.indices.map { i ->
        DailyForecast(
            date = LocalDate.parse(daily.time[i]),
            maxTemp = daily.tempMax[i].roundToInt(),
            minTemp = daily.tempMin[i].roundToInt(),
            condition = daily.weatherCode[i].toWeatherCondition(),
        )
    }

    return WeatherForecast(current = cur, hourly = hourlyList, daily = dailyList)
}

fun GeoResultDto.toDomain(): GeoLocation = GeoLocation(
    name = name,
    latitude = latitude,
    longitude = longitude,
    admin1 = admin1,
    country = country,
)
