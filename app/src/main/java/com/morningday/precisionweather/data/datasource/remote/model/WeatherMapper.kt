package com.morningday.precisionweather.data.datasource.remote.model

import com.morningday.precisionweather.domain.model.DailyForecast
import com.morningday.precisionweather.domain.model.HourlyForecast
import com.morningday.precisionweather.domain.model.Weather
import com.morningday.precisionweather.domain.model.WeatherCurrent
import com.morningday.precisionweather.domain.model.WeatherLocation
import com.morningday.precisionweather.domain.model.WeatherUnits
import java.time.LocalDate
import java.time.OffsetDateTime

fun WeatherResponse.toDomain(): Weather = Weather(
    location = WeatherLocation(
        name = location.name,
        lat = location.lat,
        lon = location.lon,
        tz = location.tz
    ),
    current = WeatherCurrent(
        time = OffsetDateTime.parse(current.time),
        tempF = current.temp_f.toDouble(),
        tempC = current.temp_c,
        feelsLikeF = current.feels_like_f.toDouble(),
        feelsLikeC = current.feels_like_c,
        condition = current.condition,
        icon = current.icon,
        humidityPercent = current.humidity,
        windMph = current.wind_mph.toDouble(),
        windKph = current.wind_kph.toDouble(),
        sunrise = OffsetDateTime.parse(current.sunrise),
        sunset = OffsetDateTime.parse(current.sunset)
    ),
    hourly = hourly.map {
        HourlyForecast(
            time = OffsetDateTime.parse(it.time),
            tempF = it.temp_f.toDouble(),
            tempC = it.temp_c,
            condition = it.condition,
            icon = it.icon
        )
    },
    daily = daily.map {
        DailyForecast(
            date = LocalDate.parse(it.date),
            highF = it.high_f.toDouble(),
            lowF = it.low_f.toDouble(),
            highC = it.high_c,
            lowC = it.low_c,
            condition = it.condition,
            icon = it.icon
        )
    },
    iconKey = icon_key.toMap(),
    units = WeatherUnits(
        temperature = units.temperature,
        wind = units.wind
    )
)
