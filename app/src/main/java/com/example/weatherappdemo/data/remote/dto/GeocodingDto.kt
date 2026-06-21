package com.example.weatherappdemo.data.remote.dto

import kotlinx.serialization.Serializable

/** Raw Open-Meteo geocoding (city search) response. */
@Serializable
data class GeocodingResponseDto(
    val results: List<GeoResultDto>? = null,
)

@Serializable
data class GeoResultDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val admin1: String? = null,
    val country: String? = null,
)
