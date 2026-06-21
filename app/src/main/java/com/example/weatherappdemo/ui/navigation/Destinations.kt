package com.example.weatherappdemo.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

/** The three bottom-navigation destinations. */
enum class Destination(val route: String, val label: String, val icon: ImageVector) {
    TODAY("today", "Today", Icons.Filled.WbSunny),
    FORECAST("forecast", "7-Day", Icons.Filled.CalendarMonth),
    SEARCH("search", "Search", Icons.Filled.Search),
}
