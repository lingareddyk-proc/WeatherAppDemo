package com.example.weatherappdemo.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** Unit tests for [GeoLocation] derived values and the seed default. */
class GeoLocationTest {

    @Test
    fun subtitle_joinsAdmin1AndCountry() {
        val geo = GeoLocation("Paris", 48.85, 2.35, admin1 = "Île-de-France", country = "France")
        assertEquals("Île-de-France, France", geo.subtitle)
    }

    @Test
    fun subtitle_omitsMissingParts() {
        assertEquals("Japan", GeoLocation("Tokyo", 35.68, 139.69, country = "Japan").subtitle)
        assertEquals("Oregon", GeoLocation("Portland", 45.52, -122.68, admin1 = "Oregon").subtitle)
        assertEquals("", GeoLocation("Atlantis", 0.0, 0.0).subtitle)
    }

    @Test
    fun default_isSanFrancisco() {
        val sf = GeoLocation.DEFAULT
        assertEquals("San Francisco", sf.name)
        assertEquals(37.7749, sf.latitude, 0.0001)
        assertEquals(-122.4194, sf.longitude, 0.0001)
        assertEquals("California, United States", sf.subtitle)
    }
}
