package com.ganz.launcher.feature.weather

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

data class WeatherState(
    val temperature: String = "26°C",
    val condition: String = "Berawan",
    val location: String = "Jakarta",
    val isLoading: Boolean = false,
    val error: String? = null
)

class WeatherService {
    var state by mutableStateOf(WeatherState())
        private set

    fun refreshWeather(city: String = "Jakarta") {
        state = state.copy(isLoading = true, error = null)
        // Simulated responsive weather refresh
        state = WeatherState(
            temperature = "26°C",
            condition = "Berawan",
            location = city,
            isLoading = false
        )
    }

    fun updateCity(newCity: String) {
        refreshWeather(newCity)
    }
}
