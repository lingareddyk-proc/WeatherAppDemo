package com.example.weatherappdemo.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherappdemo.di.ServiceLocator
import com.example.weatherappdemo.domain.model.GeoLocation
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

sealed interface SearchUiState {
    data object Empty : SearchUiState
    data object NoResults : SearchUiState
    data class Results(val locations: List<GeoLocation>) : SearchUiState
    data class Error(val message: String) : SearchUiState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel : ViewModel() {

    private val repository = ServiceLocator.weatherRepository
    private val locationStore = ServiceLocator.locationStore

    private val _query = MutableStateFlow("")
    val queryText: StateFlow<String> = _query.asStateFlow()

    val uiState: StateFlow<SearchUiState> = _query
        .debounce(300)
        .distinctUntilChanged()
        .mapLatest { query ->
            if (query.isBlank()) {
                SearchUiState.Empty
            } else {
                try {
                    val results = repository.searchLocations(query.trim())
                    if (results.isEmpty()) SearchUiState.NoResults else SearchUiState.Results(results)
                } catch (e: Exception) {
                    SearchUiState.Error(e.message ?: "Search failed. Check your connection.")
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState.Empty)

    fun onQueryChange(text: String) {
        _query.value = text
    }

    fun onSelect(location: GeoLocation) {
        locationStore.select(location)
    }
}
