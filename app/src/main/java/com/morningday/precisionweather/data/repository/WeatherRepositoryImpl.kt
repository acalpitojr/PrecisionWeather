package com.morningday.precisionweather.data.repository

import com.morningday.precisionweather.data.datasource.remote.model.Current
import com.morningday.precisionweather.data.datasource.remote.model.Daily
import com.morningday.precisionweather.data.datasource.remote.model.Hourly
import com.morningday.precisionweather.data.datasource.remote.model.Location
import com.morningday.precisionweather.data.datasource.remote.model.Units
import com.morningday.precisionweather.data.datasource.remote.model.WeatherResponse
import com.morningday.precisionweather.data.datasource.remote.model.toDomain
import com.morningday.precisionweather.domain.WeatherRepositoryInterface
import com.morningday.precisionweather.domain.model.Weather
import retrofit2.Response


/*TODO Use a live API by injecting Retrofit,
  for now lets fake it by creating a fake response here itself*/
class WeatherRepositoryImpl: WeatherRepositoryInterface {

    override suspend fun getCurrentWeather(): Weather  {
        //create a fake response using this fake data that would have been returned from a live api
        //on a real failure, we could throw an exception that a VM would have to catch.
        val fakeResponse = WeatherResponse(
            location = Location(
                name = "San Tan Valley, AZ",
                lat = 33.191,
                lon = -111.528,
                tz = "America/Phoenix"
            ),
            current = Current(
                time = "2025-08-14T14:00:00-07:00",
                temp_f = 72,
                temp_c = 22.2,
                feels_like_f = 70,
                feels_like_c = 21.1,
                condition = "Sunny",
                icon = "sunny",
                humidity = 35,
                wind_mph = 7,
                wind_kph = 11,
                sunrise = "2025-08-14T05:36:00-07:00",
                sunset = "2025-08-14T19:18:00-07:00"
            ),
            hourly = listOf(
                Hourly("2025-08-14T13:00:00-07:00", 71, 21.7, "Sunny", "sunny"),
                Hourly("2025-08-14T14:00:00-07:00", 72, 22.2, "Partly cloudy", "partly_cloudy"),
                Hourly("2025-08-14T15:00:00-07:00", 73, 22.8, "Sunny", "sunny"),
                Hourly("2025-08-14T16:00:00-07:00", 74, 23.3, "Sunny", "sunny"),
                Hourly("2025-08-14T17:00:00-07:00", 74, 23.3, "Partly cloudy", "partly_cloudy"),
                Hourly("2025-08-14T18:00:00-07:00", 73, 22.8, "Sunny", "sunny")
            ),
            daily = listOf(
                Daily("2025-08-14", 95, 68, 35.0, 20.0, "Sunny", "sunny"),
                Daily("2025-08-15", 93, 67, 33.9, 19.4, "Sunny", "sunny"),
                Daily("2025-08-16", 90, 65, 32.2, 18.3, "Sunny", "sunny"),
                Daily("2025-08-17", 88, 64, 31.1, 17.8, "Partly cloudy", "partly_cloudy")
            ),
            icon_key = mapOf(
                "sunny" to "ic_sunny",
                "partly_cloudy" to "ic_partly_cloudy",
                "cloudy" to "ic_cloudy",
                "rain" to "ic_rain",
                "thunder" to "ic_thunder"
            ),
            units = Units(
                temperature = "F",
                wind = "mph"
            )
        )

        return fakeResponse.toDomain()
    }
}