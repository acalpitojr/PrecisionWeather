package com.morningday.precisionweather.presentation

import android.annotation.SuppressLint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.morningday.precisionweather.presentation.screens.detailsscreen.DetailsRoute
import com.morningday.precisionweather.presentation.screens.mainscreen.HomeRoute
import com.morningday.precisionweather.presentation.screens.mainscreen.HomeScreen
import com.morningday.precisionweather.presentation.viewmodel.WeatherViewModel

@SuppressLint("UnrememberedGetBackStackEntry")
@Composable
fun MyApp() {
    val controller = rememberNavController()
    NavHost(navController = controller, startDestination = "screen_group_1") {
        navigation(
            startDestination = "home_screen",
            route = "screen_group_1"
        ) {
            composable(route = "home_screen") {
                //shared view model for all screens in this navigation.  We use this to pass data between screens
                val parentEntry = remember(controller) { controller.getBackStackEntry("screen_group_1") }
                val sharedViewModel: WeatherViewModel = hiltViewModel(parentEntry)

                HomeRoute(
                    viewModel = sharedViewModel,
                    navToDetails = { controller.navigate("details_screen") }
                )
            }

            composable(route = "details_screen") {
                //shared view model for all screens in this navigation.  We use this to pass data between screens
                val parentEntry = remember(controller) { controller.getBackStackEntry("screen_group_1") }
                val sharedViewModel: WeatherViewModel = hiltViewModel(parentEntry)
                DetailsRoute(
                    viewModel = sharedViewModel,
                    onBack = { controller.popBackStack() }
                )
            }
        }

    }

}

