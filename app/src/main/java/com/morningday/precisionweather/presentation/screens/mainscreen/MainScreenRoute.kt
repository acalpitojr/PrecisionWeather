package com.morningday.precisionweather.presentation.screens.mainscreen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.morningday.precisionweather.presentation.audio.WeatherSoundPlayer
import com.morningday.precisionweather.presentation.viewmodel.WeatherViewModel

@Composable
fun HomeRoute(viewModel: WeatherViewModel, navToDetails: () -> Unit) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        //viewModel.getCurrentWeather()
        viewModel.fetchCurrentWeather() //trying using a flow instead of a mutex
    }

    //for sound
    val context = LocalContext.current
    val sound = remember { WeatherSoundPlayer(context) }

    val icon = uiState.value.weather?.current?.icon
    LaunchedEffect(icon) {
        if (icon != null) sound.playFor(icon)
    }
    DisposableEffect(Unit) {
        onDispose { sound.stop() }
    }

    HomeScreen(
        state = uiState.value,
        onRefresh = {
            //viewModel.getCurrentWeather()
            viewModel.fetchCurrentWeather() //trying to use a flow instead of a mutex to control api calls
        },
        onSeeDetails = navToDetails
    )
}