package com.morningday.precisionweather.presentation.screens.mainscreen

import com.morningday.precisionweather.domain.model.Weather

data class MainScreenUiState(
    val weather: Weather? = null,
    val isLoading:Boolean = false
)
