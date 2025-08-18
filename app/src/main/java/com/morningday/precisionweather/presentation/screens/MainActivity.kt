package com.morningday.precisionweather.presentation.screens

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.morningday.precisionweather.presentation.screens.mainscreen.HomeScreen
import com.morningday.precisionweather.presentation.viewmodel.MainScreenViewModel
import com.morningday.precisionweather.ui.theme.PrecisionWeatherTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewmodel: MainScreenViewModel = viewModel()

            PrecisionWeatherTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    /*Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )*/
                    HomeScreen(
                        state = viewmodel.uiState.collectAsStateWithLifecycle().value,
                        onRefresh = { } ,
                        onSeeDetails = { }
                    )
                    //MainScreen(viewmodel)
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PrecisionWeatherTheme {
        Greeting("Android")
    }
}

@Composable
fun MainScreen(viewModel: MainScreenViewModel){
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    Text("$uiState")
}