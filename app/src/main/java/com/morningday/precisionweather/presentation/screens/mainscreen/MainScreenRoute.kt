package com.morningday.precisionweather.presentation.screens.mainscreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.morningday.precisionweather.presentation.viewmodel.WeatherViewModel

@Composable
fun HomeRoute(viewModel: WeatherViewModel, navToDetails: ()->Unit) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.getCurrentWeather() }

    HomeScreen(
        state = uiState.value,
        onRefresh = { viewModel.getCurrentWeather() },
        onSeeDetails = navToDetails
    )
}