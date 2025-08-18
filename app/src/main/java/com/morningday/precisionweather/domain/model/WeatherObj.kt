package com.morningday.precisionweather.domain.model

import java.time.LocalDate
import java.time.OffsetDateTime

data class Weather(
    val location: WeatherLocation,
    val current: WeatherCurrent,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val iconKey: Map<String, String>,
    val units: WeatherUnits
)

data class WeatherLocation(
    val name: String,
    val lat: Double,
    val lon: Double,
    val tz: String         // Keep original tz id if you need to display or convert later
)

data class WeatherCurrent(
    val time: OffsetDateTime,
    val tempF: Double,
    val tempC: Double,
    val feelsLikeF: Double,
    val feelsLikeC: Double,
    val condition: String,
    val icon: String,
    val humidityPercent: Int,
    val windMph: Double,
    val windKph: Double,
    val sunrise: OffsetDateTime,
    val sunset: OffsetDateTime
)

data class HourlyForecast(
    val time: OffsetDateTime,
    val tempF: Double,
    val tempC: Double,
    val condition: String,
    val icon: String
)

data class DailyForecast(
    val date: LocalDate,
    val highF: Double,
    val lowF: Double,
    val highC: Double,
    val lowC: Double,
    val condition: String,
    val icon: String
)

data class WeatherUnits(
    val temperature: String, // e.g., "F" or "C"
    val wind: String         // e.g., "mph" or "kph"
)


