package com.example.weatherappdemo.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherappdemo.di.ServiceLocator
import com.example.weatherappdemo.domain.model.GeoLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TodayViewModel : ViewModel() {

    private val repository = ServiceLocator.weatherRepository
    private val locationStore = ServiceLocator.locationStore

    private val _uiState = MutableStateFlow<TodayUiState>(TodayUiState.Loading)
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            locationStore.selected.collectLatest { location -> load(location) }
        }
    }

    fun retry() {
        viewModelScope.launch { load(locationStore.selected.value) }
    }

    private suspend fun load(location: GeoLocation) {
        _uiState.value = TodayUiState.Loading
        _uiState.value = try {
            val forecast = repository.getForecast(location.latitude, location.longitude)
            TodayUiState.Success(location, forecast.current, forecast.hourly)
        } catch (e: Exception) {
            TodayUiState.Error(e.message ?: "Couldn't load weather. Check your connection.")
        }
    }
}
