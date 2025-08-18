package com.morningday.precisionweather.presentation.screens.detailsscreen

import com.morningday.precisionweather.domain.model.Weather

data class DetailsScreenUiState(
    val weather: Weather? = null,
)
