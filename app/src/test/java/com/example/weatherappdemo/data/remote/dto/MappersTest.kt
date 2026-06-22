package com.example.weatherappdemo.data.remote.dto

import com.example.weatherappdemo.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

/** Unit tests for the columnar-array → domain mappers. */
class MappersTest {

    private fun hourlyTimes(count: Int): List<String> {
        val base = LocalDateTime.parse("2026-06-22T00:00")
        return (0 until count).map { base.plusHours(it.toLong()).toString() }
    }

    private fun forecastDto(hourCount: Int = 6): ForecastResponseDto = ForecastResponseDto(
        current = CurrentDto(
            temperature = 20.6,
            apparentTemperature = 18.4,
            humidity = 55,
            windSpeed = 12.3,
            weatherCode = 0,
            isDay = 1,
        ),
        hourly = HourlyDto(
            time = hourlyTimes(hourCount),
            temperature = List(hourCount) { 15.5 },
            weatherCode = List(hourCount) { 61 },
        ),
        daily = DailyDto(
            time = listOf("2026-06-22", "2026-06-23"),
            weatherCode = listOf(3, 95),
            tempMax = listOf(24.7, 26.2),
            tempMin = listOf(12.4, 13.8),
        ),
    )

    @Test
    fun current_roundsTemperaturesAndMapsFlags() {
        val current = forecastDto().toDomain().current
        assertEquals(21, current.temperature)          // 20.6 -> 21
        assertEquals(18, current.apparentTemperature)   // 18.4 -> 18
        assertEquals(55, current.humidity)
        assertEquals(12.3, current.windSpeed, 0.0001)
        assertEquals(WeatherCondition.CLEAR, current.condition)
        assertTrue(current.isDay)
    }

    @Test
    fun current_isDayZero_mapsToNight() {
        val dto = forecastDto().let { it.copy(current = it.current.copy(isDay = 0)) }
        assertFalse(dto.toDomain().current.isDay)
    }

    @Test
    fun hourly_zipsArraysByIndex() {
        val hourly = forecastDto(hourCount = 3).toDomain().hourly
        assertEquals(3, hourly.size)
        assertEquals(LocalDateTime.parse("2026-06-22T00:00"), hourly[0].time)
        assertEquals(LocalDateTime.parse("2026-06-22T02:00"), hourly[2].time)
        assertEquals(16, hourly[0].temperature)                 // 15.5 -> 16
        assertEquals(WeatherCondition.RAIN, hourly[0].condition) // code 61
    }

    @Test
    fun hourly_isCappedAt24Entries() {
        val hourly = forecastDto(hourCount = 30).toDomain().hourly
        assertEquals(24, hourly.size)
    }

    @Test
    fun daily_zipsArraysByIndex() {
        val daily = forecastDto().toDomain().daily
        assertEquals(2, daily.size)
        assertEquals(LocalDate.parse("2026-06-22"), daily[0].date)
        assertEquals(25, daily[0].maxTemp)                        // 24.7 -> 25
        assertEquals(12, daily[0].minTemp)                        // 12.4 -> 12
        assertEquals(WeatherCondition.CLOUDY, daily[0].condition) // code 3
        assertEquals(WeatherCondition.THUNDERSTORM, daily[1].condition) // code 95
    }

    @Test
    fun geoResult_mapsAllFields() {
        val geo = GeoResultDto(
            name = "Berlin",
            latitude = 52.52,
            longitude = 13.405,
            admin1 = "Berlin",
            country = "Germany",
        ).toDomain()

        assertEquals("Berlin", geo.name)
        assertEquals(52.52, geo.latitude, 0.0001)
        assertEquals(13.405, geo.longitude, 0.0001)
        assertEquals("Berlin", geo.admin1)
        assertEquals("Germany", geo.country)
    }

    @Test
    fun geoResult_preservesNullOptionalFields() {
        val geo = GeoResultDto(name = "Nowhere", latitude = 0.0, longitude = 0.0).toDomain()
        assertEquals(null, geo.admin1)
        assertEquals(null, geo.country)
    }
}
