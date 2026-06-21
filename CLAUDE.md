# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## ⚠️ Critical project constraint: this app is intentionally NOT offline-capable

`WeatherAppDemo` is a demo app for showcasing Claude Code. It is **deliberately naive** and that is by design — do not "improve" it by adding caching, persistence, or connectivity handling unless the user explicitly asks. The offline-first refactor (Room, cache-and-serve repository, offline indicator, persisting the last location) is **reserved to be implemented live during a Claude Code demo**.

Specifically, leave these absent:
- `WeatherRepository` is a thin pass-through — every call hits the network, no caching, no DB.
- No Room / no DAO.
- No connectivity observation. Network failure surfaces as an `Error` state with a Retry button — this is intentional and is the demo's motivation.
- `LocationStore` is in-memory only (resets on process death).

## Commands

Run from the repo root (`/Users/lingareddyk/AndroidProjects`). Wrapper is Gradle 8.13.

- Build debug APK: `./gradlew :app:assembleDebug`
- Install on a running emulator/device: `./gradlew :app:installDebug`
- Launch the app: `adb shell am start -n com.example.weatherappdemo/.MainActivity`
- Android lint: `./gradlew :app:lintDebug`
- Unit tests: `./gradlew :app:testDebugUnitTest`
- A single test: `./gradlew :app:testDebugUnitTest --tests "com.example.weatherappdemo.ExampleUnitTest.addition_isCorrect"`

There is no app-specific test suite yet (only the template `ExampleUnitTest`); verification is done by running on an emulator and observing the screens.

## Architecture

Single-module Android app, Kotlin + Jetpack Compose (Material 3), package `com.example.weatherappdemo`. Data source is **Open-Meteo** (no API key). Dependencies are declared in `gradle/libs.versions.toml` and consumed via the version catalog in `app/build.gradle`.

**Layered, unidirectional data flow:** `Screen` (Compose) → `ViewModel` (exposes `StateFlow<UiState>`) → `WeatherRepository` → `WeatherApi` (Retrofit) → Open-Meteo. DTOs are mapped to domain models before leaving the data layer.

**Manual DI — `di/ServiceLocator.kt`:** a plain `object` that lazily builds `Json`, `OkHttpClient`, `Retrofit`, the `WeatherApi`, the singleton `WeatherRepository`, and the singleton `LocationStore`. There is **no Hilt** on purpose. ViewModels have no-arg constructors and pull their dependencies from `ServiceLocator` directly, so screens create them with `viewModel()`. When the offline-first refactor adds a Room DAO, wire it through here.

**Shared selected-location state — `data/LocationStore.kt`:** holds a `StateFlow<GeoLocation>` (seeded with `GeoLocation.DEFAULT` = San Francisco). The Search screen calls `select()`; the Today and Forecast ViewModels each `collectLatest` on it and reload. Because both screens observe the same store, selecting a city in Search updates both — and both independently fetch the full forecast (no shared cache; intentional).

**Open-Meteo columnar parsing:** the forecast endpoint returns *parallel arrays* keyed by field (`hourly.time[]`, `hourly.temperature_2m[]`, …), not arrays of objects. `data/remote/dto/Mappers.kt` zips these arrays by index into `HourlyForecast`/`DailyForecast` lists. Geocoding lives on a different host (`geocoding-api.open-meteo.com`), so `WeatherApi.searchLocations` uses an absolute `@Url` (`WeatherApi.GEOCODING_URL`) while forecast uses the Retrofit base URL.

**Weather visuals pipeline:** WMO weather code → `domain/WeatherCodes.kt` `Int.toWeatherCondition()` → `WeatherCondition` enum → drives both the emoji (`ui/components/WeatherIcon.kt`) and the screen background (`ui/components/WeatherGradient.kt` `gradientFor(condition, isDay)`). The current weather's `is_day` flag switches gradients between day and night variants.

**Navigation & theme:** `ui/navigation/WeatherNavHost.kt` is a `Scaffold` + Material 3 `NavigationBar` with three `Destination`s (Today / 7-Day / Search). Screens draw a full-bleed gradient under the status bar (only the bottom inset is consumed; content uses `statusBarsPadding()`). The theme (`ui/theme/`) replaces the template purple with a vivid sky-blue/amber/coral palette and **disables Material You dynamic color** (`dynamicColor = false`) so the curated look stays consistent.

## Gotchas

- **AGP is pinned to 8.13.0 for IDE compatibility — do NOT bump to AGP 9.x.** The installed Android Studio supports AGP only up to 8.13.0; AGP 9.x makes Studio refuse to sync ("incompatible version… Latest supported version is AGP 8.13.0"). Because this is AGP 8.x (no built-in Kotlin), the `org.jetbrains.kotlin.android` plugin **must** be applied in both `build.gradle` files, and `android { kotlinOptions { jvmTarget = '11' } }` configures the Kotlin JVM target. Gradle wrapper is pinned to 8.13 to match.
- **Some AndroidX libs are held back to stay AGP-8.13-compatible.** `androidx.core:core-ktx` is 1.16.0 and `androidx.lifecycle:*` is 2.9.0 — the 1.19.0 / 2.11.0 releases hard-require AGP 9.1.0+ (enforced via AAR metadata; the build fails at `checkDebugAarMetadata`, not at compile). Don't upgrade these without also moving to a Studio/AGP 9.x. `compileSdk`/`targetSdk` are 37 (AGP 8.13 only *warns* about compiling against SDK 37; it builds fine).
- **kotlinx-serialization Retrofit converter import:** use `com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory` (note the `com.jakewharton` prefix). The JVM facade exposes a `create` method via `@JvmName`, which is misleading — the Kotlin-visible API is the `Json.asConverterFactory(MediaType)` extension.
- Retrofit interface validation (e.g. the `@Url` + `@Query` combination in `WeatherApi`) is checked at runtime on first use, not at compile time.
