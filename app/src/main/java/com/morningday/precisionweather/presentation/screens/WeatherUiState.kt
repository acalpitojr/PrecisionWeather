package com.morningday.precisionweather.presentation.screens

import com.morningday.precisionweather.domain.model.Weather

data class WeatherUiState(
    val weather: Weather? = null,
    val isLoading:Boolean = false
)