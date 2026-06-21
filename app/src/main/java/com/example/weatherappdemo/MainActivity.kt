package com.example.weatherappdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.weatherappdemo.ui.navigation.WeatherNavHost
import com.example.weatherappdemo.ui.theme.WeatherAppDemoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppDemoTheme {
                WeatherNavHost()
            }
        }
    }
}
