package com.example.weatherappdemo.data

import com.example.weatherappdemo.domain.model.GeoLocation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the currently selected location, shared across the Today and 7-Day screens.
 *
 * NOTE: in-memory only — resets on process death. Persisting the last location is
 * intentionally left out (part of the offline-first work demoed live).
 */
class LocationStore {
    private val _selected = MutableStateFlow(GeoLocation.DEFAULT)
    val selected: StateFlow<GeoLocation> = _selected.asStateFlow()

    fun select(location: GeoLocation) {
        _selected.value = location
    }
}
