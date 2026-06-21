package com.example.weatherappdemo.di

import com.example.weatherappdemo.data.LocationStore
import com.example.weatherappdemo.data.WeatherRepository
import com.example.weatherappdemo.data.remote.WeatherApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

/**
 * Tiny manual dependency container. No Hilt on purpose — fewer moving parts, and
 * the offline-first refactor wires its future Room DAO through this same place.
 */
object ServiceLocator {

    private const val BASE_URL = "https://api.open-meteo.com/"

    private val json = Json { ignoreUnknownKeys = true }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            )
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    private val weatherApi: WeatherApi by lazy { retrofit.create(WeatherApi::class.java) }

    val weatherRepository: WeatherRepository by lazy { WeatherRepository(weatherApi) }

    val locationStore: LocationStore by lazy { LocationStore() }
}
