package com.example.weatherappdemo.ui.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherappdemo.di.ServiceLocator
import com.example.weatherappdemo.domain.model.DailyForecast
import com.example.weatherappdemo.domain.model.GeoLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface ForecastUiState {
    data object Loading : ForecastUiState
    data class Success(val location: GeoLocation, val daily: List<DailyForecast>) : ForecastUiState
    data class Error(val message: String) : ForecastUiState
}

class ForecastViewModel : ViewModel() {

    private val repository = ServiceLocator.weatherRepository
    private val locationStore = ServiceLocator.locationStore

    private val _uiState = MutableStateFlow<ForecastUiState>(ForecastUiState.Loading)
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            locationStore.selected.collectLatest { location -> load(location) }
        }
    }

    fun retry() {
        viewModelScope.launch { load(locationStore.selected.value) }
    }

    private suspend fun load(location: GeoLocation) {
        _uiState.value = ForecastUiState.Loading
        _uiState.value = try {
            val forecast = repository.getForecast(location.latitude, location.longitude)
            ForecastUiState.Success(location, forecast.daily)
        } catch (e: Exception) {
            ForecastUiState.Error(e.message ?: "Couldn't load forecast. Check your connection.")
        }
    }
}
