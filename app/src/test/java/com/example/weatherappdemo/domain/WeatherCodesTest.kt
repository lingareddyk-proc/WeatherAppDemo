package com.example.weatherappdemo.domain

import com.example.weatherappdemo.domain.model.WeatherCondition
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for the WMO weather-code → [WeatherCondition] mapping. */
class WeatherCodesTest {

    @Test
    fun clearSky_mapsToClear() {
        assertEquals(WeatherCondition.CLEAR, 0.toWeatherCondition())
    }

    @Test
    fun mainlyClearAndPartlyCloudy_mapToPartlyCloudy() {
        assertEquals(WeatherCondition.PARTLY_CLOUDY, 1.toWeatherCondition())
        assertEquals(WeatherCondition.PARTLY_CLOUDY, 2.toWeatherCondition())
    }

    @Test
    fun overcast_mapsToCloudy() {
        assertEquals(WeatherCondition.CLOUDY, 3.toWeatherCondition())
    }

    @Test
    fun fogCodes_mapToFog() {
        assertEquals(WeatherCondition.FOG, 45.toWeatherCondition())
        assertEquals(WeatherCondition.FOG, 48.toWeatherCondition())
    }

    @Test
    fun drizzleCodes_mapToDrizzle() {
        listOf(51, 53, 55, 56, 57).forEach {
            assertEquals("code $it", WeatherCondition.DRIZZLE, it.toWeatherCondition())
        }
    }

    @Test
    fun rainCodes_mapToRain() {
        listOf(61, 63, 65, 66, 67).forEach {
            assertEquals("code $it", WeatherCondition.RAIN, it.toWeatherCondition())
        }
    }

    @Test
    fun snowCodes_mapToSnow() {
        listOf(71, 73, 75, 77, 85, 86).forEach {
            assertEquals("code $it", WeatherCondition.SNOW, it.toWeatherCondition())
        }
    }

    @Test
    fun showerCodes_mapToShowers() {
        listOf(80, 81, 82).forEach {
            assertEquals("code $it", WeatherCondition.SHOWERS, it.toWeatherCondition())
        }
    }

    @Test
    fun thunderstormCodes_mapToThunderstorm() {
        listOf(95, 96, 99).forEach {
            assertEquals("code $it", WeatherCondition.THUNDERSTORM, it.toWeatherCondition())
        }
    }

    @Test
    fun unknownCode_fallsBackToCloudy() {
        // Codes outside the WMO table fall through the `else` branch.
        assertEquals(WeatherCondition.CLOUDY, 4.toWeatherCondition())
        assertEquals(WeatherCondition.CLOUDY, (-1).toWeatherCondition())
        assertEquals(WeatherCondition.CLOUDY, 1000.toWeatherCondition())
    }
}
