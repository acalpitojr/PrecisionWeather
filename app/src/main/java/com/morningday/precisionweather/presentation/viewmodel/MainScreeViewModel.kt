package com.morningday.precisionweather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morningday.precisionweather.domain.WeatherRepositoryInterface
import com.morningday.precisionweather.presentation.screens.mainscreen.MainScreenUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject

@HiltViewModel
class MainScreenViewModel @Inject constructor(
    private val weatherRepo: WeatherRepositoryInterface
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainScreenUiState())
    val uiState: StateFlow<MainScreenUiState> = _uiState

    private val fetchWeatherMutex = Mutex()


    init {
        getCurrentWeather()
    }



    fun getCurrentWeather() {
        viewModelScope.launch {
            if (fetchWeatherMutex.tryLock()) {
                try {
                    _uiState.update{it.copy(isLoading = true)}
                    val currentWeather = weatherRepo.getCurrentWeather()
                    _uiState.update { it.copy(weather = currentWeather, isLoading = false) }
                } catch (e: Exception) {
                    // TODO: emit a one-time UI event instead of println,
                    //  handle different exceptions as required
                    println("getCurrentWeather error: $e")
                } finally {
                    _uiState.update { it.copy(isLoading = false) }
                    fetchWeatherMutex.unlock()
                }
            } else{
                println("currently getting weather")
            }
        }
    }
}
