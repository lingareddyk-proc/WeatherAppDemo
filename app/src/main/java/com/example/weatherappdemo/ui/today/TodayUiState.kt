package com.example.weatherappdemo.ui.today

import com.example.weatherappdemo.domain.model.CurrentWeather
import com.example.weatherappdemo.domain.model.GeoLocation
import com.example.weatherappdemo.domain.model.HourlyForecast

sealed interface TodayUiState {
    data object Loading : TodayUiState
    data class Success(
        val location: GeoLocation,
        val current: CurrentWeather,
        val hourly: List<HourlyForecast>,
    ) : TodayUiState

    data class Error(val message: String) : TodayUiState
}
