package com.example.weatherappdemo.ui.today

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.weatherappdemo.domain.model.HourlyForecast
import com.example.weatherappdemo.domain.model.WeatherCondition
import com.example.weatherappdemo.ui.components.ErrorView
import com.example.weatherappdemo.ui.components.LoadingView
import com.example.weatherappdemo.ui.components.WeatherIcon
import com.example.weatherappdemo.ui.components.gradientFor
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@Composable
fun TodayScreen(viewModel: TodayViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val success = state as? TodayUiState.Success
    val condition = success?.current?.condition ?: WeatherCondition.CLEAR
    val isDay = success?.current?.isDay ?: true

    Box(modifier = Modifier.fillMaxSize().background(gradientFor(condition, isDay))) {
        when (val s = state) {
            TodayUiState.Loading -> LoadingView()
            is TodayUiState.Error -> ErrorView(message = s.message, onRetry = viewModel::retry)
            is TodayUiState.Success -> TodayContent(s)
        }
    }
}

@Composable
private fun TodayContent(state: TodayUiState.Success) {
    val current = state.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            text = state.location.name,
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.SemiBold,
        )
        if (state.location.subtitle.isNotBlank()) {
            Text(
                text = state.location.subtitle,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 14.sp,
            )
        }

        WeatherIcon(
            condition = current.condition,
            isDay = current.isDay,
            fontSize = 76.sp,
            modifier = Modifier.padding(vertical = 8.dp),
        )
        Text(
            text = "${current.temperature}°",
            color = Color.White,
            fontSize = 88.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(text = current.condition.label, color = Color.White, fontSize = 20.sp)
        Text(
            text = "Feels like ${current.apparentTemperature}°",
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 16.sp,
            modifier = Modifier.padding(top = 4.dp),
        )

        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Humidity", "${current.humidity}%", Modifier.weight(1f))
            StatCard("Wind", "${current.windSpeed.roundToInt()} km/h", Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        if (state.hourly.isNotEmpty()) {
            HourlyStrip(state.hourly)
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Weather data by Open-Meteo",
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.15f),
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
            Text(
                text = value,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun HourlyStrip(hourly: List<HourlyForecast>) {
    val formatter = remember { DateTimeFormatter.ofPattern("HH:mm") }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.15f),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Hourly", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                items(hourly) { hour ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = hour.time.format(formatter),
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp,
                        )
                        WeatherIcon(
                            condition = hour.condition,
                            isDay = true,
                            fontSize = 24.sp,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                        Text(
                            text = "${hour.temperature}°",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}
