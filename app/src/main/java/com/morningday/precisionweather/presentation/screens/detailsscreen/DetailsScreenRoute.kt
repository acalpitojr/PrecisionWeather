package com.morningday.precisionweather.presentation.screens.detailsscreen

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.morningday.precisionweather.presentation.viewmodel.WeatherViewModel

@Composable
fun DetailsRoute(
    viewModel: WeatherViewModel,
    onBack: () -> Unit
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    DetailsScreen(
        state = uiState.value,
        onBack = onBack
    )
}
