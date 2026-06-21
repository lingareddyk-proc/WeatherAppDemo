package com.example.weatherappdemo.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = Color.White,
    secondary = Amber,
    onSecondary = Color(0xFF3A2E00),
    tertiary = Coral,
    onTertiary = Color.White,
    background = LightBackground,
    surface = LightSurface,
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueDark,
    onPrimary = Color(0xFF0A2740),
    secondary = AmberLight,
    onSecondary = Color(0xFF3A2E00),
    tertiary = CoralLight,
    onTertiary = Color(0xFF5A1B00),
    background = DarkBackground,
    surface = DarkSurface,
)

@Composable
fun WeatherAppDemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default: keep our curated palette consistent instead of adopting the device wallpaper colors.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
