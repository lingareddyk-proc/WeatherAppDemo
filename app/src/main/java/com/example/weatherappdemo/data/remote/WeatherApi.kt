package com.example.weatherappdemo.data.remote

import com.example.weatherappdemo.data.remote.dto.ForecastResponseDto
import com.example.weatherappdemo.data.remote.dto.GeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

/**
 * Open-Meteo REST endpoints. The forecast endpoint shares the Retrofit base URL
 * (api.open-meteo.com); geocoding lives on a different host so it uses an absolute @Url.
 */
interface WeatherApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = CURRENT_FIELDS,
        @Query("hourly") hourly: String = HOURLY_FIELDS,
        @Query("daily") daily: String = DAILY_FIELDS,
        @Query("forecast_days") forecastDays: Int = 7,
        @Query("timezone") timezone: String = "auto",
    ): ForecastResponseDto

    @GET
    suspend fun searchLocations(
        @Url url: String,
        @Query("name") name: String,
        @Query("count") count: Int = 5,
    ): GeocodingResponseDto

    companion object {
        const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search"

        private const val CURRENT_FIELDS =
            "temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day"
        private const val HOURLY_FIELDS = "temperature_2m,weather_code"
        private const val DAILY_FIELDS = "weather_code,temperature_2m_max,temperature_2m_min"
    }
}
