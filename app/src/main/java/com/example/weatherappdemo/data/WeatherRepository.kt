package com.example.weatherappdemo.data

import com.example.weatherappdemo.data.remote.WeatherApi
import com.example.weatherappdemo.data.remote.dto.toDomain
import com.example.weatherappdemo.domain.model.GeoLocation
import com.example.weatherappdemo.domain.model.WeatherForecast

/**
 * Thin pass-through repository: every call hits the network and maps DTO -> domain.
 *
 * NOTE: deliberately has NO caching / persistence. This is the seam the live
 * offline-first demo fills in (add Room, serve from DB, refresh in the background).
 */
class WeatherRepository(private val api: WeatherApi) {

    suspend fun getForecast(latitude: Double, longitude: Double): WeatherForecast =
        api.getForecast(latitude = latitude, longitude = longitude).toDomain()

    suspend fun searchLocations(query: String): List<GeoLocation> =
        api.searchLocations(url = WeatherApi.GEOCODING_URL, name = query)
            .results.orEmpty()
            .map { it.toDomain() }
}
