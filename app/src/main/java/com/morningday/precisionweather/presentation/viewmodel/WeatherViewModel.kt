package com.morningday.precisionweather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morningday.precisionweather.domain.WeatherRepositoryInterface
import com.morningday.precisionweather.presentation.screens.WeatherUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepo: WeatherRepositoryInterface
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState

    private val fetchWeatherMutex = Mutex()

    /*shared flow used to control multiple api calls*/
    private val refresheWeatherSharedFlow = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1
    )


    init {

        refresheWeatherSharedFlow
            .onStart { emit(Unit) } // initial emission to kick off getting a weather report
            .flatMapLatest { //whenever we get a new emission,  this gets triggered.
                //this ensures that any current flow is cancelled, so we are not performing concurrent fetches
                println("refresheWeatherSharedFlow emission")
                flow {
                    _uiState.update { it.copy(isLoading = true) }
                    val weather = weatherRepo.fetchCurrentWeather() // suspend call
                    println(weather)
                    emit(weather) //will trigger on Each
                }
            }
            .onEach { w ->
                //give the weather to the uiState
                println("got weather here $w")
                _uiState.update { it.copy(isLoading = false, weather = w) }
            }
            .catch { e ->
                println(e)
                if (e !is CancellationException) {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
            .launchIn(viewModelScope)
    }


    fun getCurrentWeather() {
        viewModelScope.launch {
            if (fetchWeatherMutex.tryLock()) {
                try {
                    _uiState.update { it.copy(isLoading = true) }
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
            } else {
                println("currently getting weather")
            }
        }
    }

    fun fetchCurrentWeather() {
        refresheWeatherSharedFlow.tryEmit(Unit) //triggers the flatmap latest
    }
}
