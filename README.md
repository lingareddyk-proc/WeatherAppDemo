# WeatherAppDemo

<img width="414" height="894" alt="Screenshot 2026-06-21 at 11 48 43 PM" src="https://github.com/user-attachments/assets/407f8578-f3b8-425b-8f1b-34c6fd137928" />



A small Android weather app built with **Kotlin + Jetpack Compose (Material 3)**. It shows current conditions, a 7‑day forecast, and city search, backed by the free [Open‑Meteo](https://open-meteo.com/) API (no API key required).

> This is a deliberately simple demo app used to showcase Claude Code. It is intentionally naive — every screen fetches from the network on each load, with no local caching, database, or offline handling.

## Features

- **Today** — current temperature, conditions, and weather details for the selected location.
- **7‑Day** — daily high/low forecast.
- **Search** — geocoding-based city search; selecting a city updates Today and 7‑Day together.
- **Dynamic visuals** — WMO weather codes drive an emoji icon and a day/night background gradient.

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin 2.4.0 |
| UI | Jetpack Compose · Material 3 (Compose BOM 2026.06.00) |
| Navigation | Navigation Compose 2.9.8 |
| Networking | Retrofit 3.0.0 + kotlinx-serialization converter, OkHttp logging |
| Serialization | kotlinx.serialization |
| Async | Kotlin Coroutines |
| Data source | Open‑Meteo (forecast + geocoding) |
| Build | AGP 8.13.0 · Gradle 8.13 · JVM target 11 |
| SDK | `minSdk` 26 · `compileSdk`/`targetSdk` 37 |

No Hilt and no Room by design — dependency injection is a manual `ServiceLocator`.

## Architecture

Layered, unidirectional data flow:

```
Screen (Compose) → ViewModel (StateFlow<UiState>) → WeatherRepository → WeatherApi (Retrofit) → Open‑Meteo
```

- **Manual DI** (`di/ServiceLocator.kt`) — a plain `object` that lazily builds `Json`, `OkHttpClient`, `Retrofit`, the `WeatherApi`, the singleton `WeatherRepository`, and the `LocationStore`. ViewModels have no-arg constructors and pull dependencies from here.
- **Shared selected-location state** (`data/LocationStore.kt`) — holds a `StateFlow<GeoLocation>` (seeded with San Francisco). Search calls `select()`; the Today and Forecast ViewModels each observe it and reload.
- **Open‑Meteo columnar parsing** — the forecast endpoint returns parallel arrays keyed by field (`hourly.time[]`, `hourly.temperature_2m[]`, …). `data/remote/dto/Mappers.kt` zips these by index into domain models. Geocoding lives on a different host, so `WeatherApi.searchLocations` uses an absolute `@Url`.
- **Weather visuals pipeline** — WMO code → `Int.toWeatherCondition()` → `WeatherCondition` enum → drives both the emoji (`WeatherIcon`) and the background (`WeatherGradient.gradientFor(condition, isDay)`).

### Project layout

```
app/src/main/java/com/example/weatherappdemo/
├── MainActivity.kt
├── data/
│   ├── LocationStore.kt
│   ├── WeatherRepository.kt
│   └── remote/
│       ├── WeatherApi.kt
│       └── dto/            # ForecastDto, GeocodingDto, Mappers
├── di/ServiceLocator.kt
├── domain/
│   ├── WeatherCodes.kt
│   └── model/             # CurrentWeather, DailyForecast, GeoLocation, …
└── ui/
    ├── components/        # StateViews, WeatherGradient, WeatherIcon
    ├── navigation/        # WeatherNavHost, Destinations
    ├── theme/             # Color, Theme, Type
    ├── today/             # TodayScreen, TodayViewModel, TodayUiState
    ├── forecast/          # ForecastScreen, ForecastViewModel
    └── search/            # SearchScreen, SearchViewModel
```

## Getting started

Requires JDK 11+ and an Android SDK with API 37. Open in Android Studio (AGP 8.13 compatible), or use the Gradle wrapper:

```bash
# Build a debug APK
./gradlew :app:assembleDebug

# Install on a running emulator/device
./gradlew :app:installDebug

# Launch
adb shell am start -n com.example.weatherappdemo/.MainActivity

# Lint and unit tests
./gradlew :app:lintDebug
./gradlew :app:testDebugUnitTest
```

> `local.properties` (your `sdk.dir`) is gitignored — Android Studio generates it on first sync, or create it manually pointing at your Android SDK.

## Notes

- AGP is pinned to **8.13.0** for IDE compatibility; some AndroidX libraries are held back to match. See [`CLAUDE.md`](CLAUDE.md) for the full set of build constraints.
- Network failures surface as an error state with a Retry button — there is no offline mode.
