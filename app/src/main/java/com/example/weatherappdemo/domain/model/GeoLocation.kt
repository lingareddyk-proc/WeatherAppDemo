package com.example.weatherappdemo.domain.model

/** A searchable place with the coordinates Open-Meteo's forecast endpoint needs. */
data class GeoLocation(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val admin1: String? = null,
    val country: String? = null,
) {
    /** Secondary line for search results, e.g. "California, United States". */
    val subtitle: String
        get() = listOfNotNull(admin1, country).joinToString(", ")

    companion object {
        /** Seed location so the app shows data on first launch without GPS. */
        val DEFAULT = GeoLocation(
            name = "San Francisco",
            latitude = 37.7749,
            longitude = -122.4194,
            admin1 = "California",
            country = "United States",
        )
    }
}
