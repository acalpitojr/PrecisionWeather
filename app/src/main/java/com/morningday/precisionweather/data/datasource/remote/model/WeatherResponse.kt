package com.morningday.precisionweather.data.datasource.remote.model

data class WeatherResponse(
    val location: Location,
    val current: Current,
    val hourly: List<Hourly>,
    val daily: List<Daily>,
    val icon_key: Map<String, String>,
    val units: Units
)

data class Location(
    val name: String,
    val lat: Double,
    val lon: Double,
    val tz: String
)

data class Current(
    val time: String,
    val temp_f: Int,
    val temp_c: Double,
    val feels_like_f: Int,
    val feels_like_c: Double,
    val condition: String,
    val icon: String,
    val humidity: Int,
    val wind_mph: Int,
    val wind_kph: Int,
    val sunrise: String,
    val sunset: String
)

data class Hourly(
    val time: String,
    val temp_f: Int,
    val temp_c: Double,
    val condition: String,
    val icon: String
)

data class Daily(
    val date: String,
    val high_f: Int,
    val low_f: Int,
    val high_c: Double,
    val low_c: Double,
    val condition: String,
    val icon: String
)

data class Units(
    val temperature: String,
    val wind: String
)

