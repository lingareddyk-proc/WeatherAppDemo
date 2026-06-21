package com.example.weatherappdemo.ui.forecast

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherappdemo.domain.model.DailyForecast
import com.example.weatherappdemo.domain.model.WeatherCondition
import com.example.weatherappdemo.ui.components.ErrorView
import com.example.weatherappdemo.ui.components.LoadingView
import com.example.weatherappdemo.ui.components.WeatherIcon
import com.example.weatherappdemo.ui.components.gradientFor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun ForecastScreen(viewModel: ForecastViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val success = state as? ForecastUiState.Success
    val condition = success?.daily?.firstOrNull()?.condition ?: WeatherCondition.CLEAR

    Box(modifier = Modifier.fillMaxSize().background(gradientFor(condition, isDay = true))) {
        when (val s = state) {
            ForecastUiState.Loading -> LoadingView()
            is ForecastUiState.Error -> ErrorView(message = s.message, onRetry = viewModel::retry)
            is ForecastUiState.Success -> ForecastContent(s)
        }
    }
}

@Composable
private fun ForecastContent(state: ForecastUiState.Success) {
    val dayFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d") }
    val today = remember { LocalDate.now() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = "${state.location.name} — 7-Day",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            )
        }
        items(state.daily) { day ->
            DayRow(day = day, isToday = day.date == today, dayFormatter = dayFormatter)
        }
    }
}

@Composable
private fun DayRow(day: DailyForecast, isToday: Boolean, dayFormatter: DateTimeFormatter) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.15f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isToday) "Today" else day.date.format(dayFormatter),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.weight(1f),
            )
            WeatherIcon(condition = day.condition, isDay = true, fontSize = 28.sp)
            Text(
                text = "  ${day.maxTemp}° / ${day.minTemp}°",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}
