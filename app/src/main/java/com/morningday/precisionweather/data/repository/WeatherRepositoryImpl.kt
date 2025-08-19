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
import kotlinx.coroutines.delay
import retrofit2.Response
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.random.Random
import kotlin.uuid.Uuid.Companion.random


/*TODO Use a live API by injecting Retrofit,
  for now lets fake it by creating a fake response here itself*/
class WeatherRepositoryImpl: WeatherRepositoryInterface {

 /*   override suspend fun getCurrentWeather(): Weather  {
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
    }*/

    override suspend fun getCurrentWeather(): Weather {
        // Simulate network
        delay(500)

        val zone = ZoneId.of("America/Phoenix")
        val now = OffsetDateTime.now(zone).withSecond(0).withNano(0)
        val iso = DateTimeFormatter.ISO_OFFSET_DATE_TIME

        // --- Random helpers ---
        fun f2c(f: Int): Double = ((f - 32) * 5.0 / 9.0).let { ((it * 10.0).toInt() / 10.0) } // 1 decimal
        fun windMph(): Int = Random.nextInt(0, 21)
        fun humidity(): Int = Random.nextInt(10, 91)
        fun iconFor(f: Int) = if (f % 2 == 0) "sunny" else "partly_cloudy"

        // Base temperature around AZ summer-ish
        val baseF = Random.nextInt(60, 106)
        val feelsF = (baseF + Random.nextInt(-4, 5)).coerceIn(40, 120)

        // Pick a matching pair once
        val (cond, iconCode) = listOf(
            "Sunny" to "sunny",
            "Partly cloudy" to "partly_cloudy",
            "Cloudy" to "cloudy",
            "Rain" to "rain",
            "Thunderstorms" to "thunder"
        ).random()


        val mph = windMph()
        val kph = (mph * 1.609).toInt()

        val fakeResponse = WeatherResponse(
            location = Location(
                name = "San Tan Valley, AZ",
                lat = 33.191,
                lon = -111.528,
                tz = "America/Phoenix"
            ),
            current = Current(
                time = iso.format(now),
                temp_f = baseF,
                temp_c = f2c(baseF),
                feels_like_f = feelsF,
                feels_like_c = f2c(feelsF),
                condition = cond,          // ← from pair
                icon = iconCode,           // ← from pair
                humidity = humidity(),
                wind_mph = mph,            // ← consistent mph/kph
                wind_kph = kph,
                sunrise = iso.format(now.withHour(5).withMinute(36).withSecond(0)),
                sunset = iso.format(now.withHour(19).withMinute(18).withSecond(0))
            ),
            hourly = List(6) { idx ->
                val f = (baseF + (idx - 1)).coerceIn(40, 120)
                Hourly(
                    time = iso.format(now.withMinute(0).plusHours(idx.toLong())),
                    temp_f = f,
                    temp_c = f2c(f),
                    condition = if (idx % 2 == 0) "Sunny" else "Partly cloudy",
                    icon = iconFor(f)
                )
            },
            daily = List(7) { d ->
                val highF = (baseF + 10 + Random.nextInt(-3, 4)).coerceIn(50, 120)
                val lowF = (highF - Random.nextInt(10, 20)).coerceAtLeast(30)
                Daily(
                    date = now.toLocalDate().plusDays(d.toLong()).toString(),
                    high_f = highF,
                    low_f = lowF,
                    high_c = f2c(highF),
                    low_c = f2c(lowF),
                    condition = if (d % 2 == 0) "Sunny" else "Partly cloudy",
                    icon = iconFor(highF)
                )
            },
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