package com.morningday.precisionweather.domain

import com.morningday.precisionweather.data.datasource.remote.model.WeatherResponse
import com.morningday.precisionweather.domain.model.Weather
import retrofit2.Response

interface WeatherRepositoryInterface {
    suspend fun getCurrentWeather(): Weather
}