package com.morningday.precisionweather.presentation.screens.detailsscreen


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morningday.precisionweather.data.datasource.remote.model.Current
import com.morningday.precisionweather.data.datasource.remote.model.Daily
import com.morningday.precisionweather.data.datasource.remote.model.Hourly
import com.morningday.precisionweather.data.datasource.remote.model.Location
import com.morningday.precisionweather.data.datasource.remote.model.Units
import com.morningday.precisionweather.data.datasource.remote.model.WeatherResponse
import com.morningday.precisionweather.data.datasource.remote.model.toDomain
import com.morningday.precisionweather.domain.model.*
import com.morningday.precisionweather.presentation.composables.DailyRowItem
import com.morningday.precisionweather.presentation.composables.HourlyRow
import com.morningday.precisionweather.presentation.screens.WeatherUiState
import com.morningday.precisionweather.presentation.util.formatTemp
import com.morningday.precisionweather.presentation.util.formatWind
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    state: WeatherUiState,
    onBack: () -> Unit
) {
    val weather = state.weather
    val locationName = weather?.location?.name ?: "—"

    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val tabs = listOf("Today", "Hourly", "7 day")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details — $locationName") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { inner ->
        if (weather == null) {
            Box(Modifier
                .fillMaxSize()
                .padding(inner), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(inner)
                    .fillMaxSize()
            ) {
                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { i, title ->
                        Tab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            text = { Text(title) }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> TodayTab(weather, Modifier
                        .weight(1f)
                        .fillMaxWidth())
                    1 -> HourlyTab(weather, Modifier
                        .weight(1f)
                        .fillMaxWidth())
                    2 -> SevenDayTab(weather, Modifier
                        .weight(1f)
                        .fillMaxWidth())
                }
            }
        }
    }
}

/* ---------- Tab bodies ---------- */

@Composable
private fun TodayTab(weather: Weather, modifier: Modifier = Modifier) {
    val current = weather.current
    val units = weather.units
    val timeFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Text(
            "${current.tempF.toInt()}°${units.temperature}",
            style = MaterialTheme.typography.displaySmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(current.condition, style = MaterialTheme.typography.titleMedium)

        // Stats grid
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                StatRow("Time", current.time.format((timeFmt)))
                StatRow("Humidity", "${current.humidityPercent}%")
                StatRow("Wind", formatWind(current.windMph, current.windKph, units))
                StatRow("Sunrise", current.sunrise.format(timeFmt))
                StatRow("Sunset", current.sunset.format(timeFmt))
                StatRow("Feels like", formatTemp(current.feelsLikeF, current.feelsLikeC, units))
                //we can add more stats here if required
            }
        }
    }
}

@Composable
private fun HourlyTab(weather: Weather, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Hourly today", style = MaterialTheme.typography.titleMedium)
        HourlyRow(hourly = todayOnly(weather.hourly, weather.current.time.toLocalDate()), units = weather.units)
    }
}

@Composable
private fun SevenDayTab(weather: Weather, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Daily7DayRow(daily = weather.daily, units = weather.units)
    }
}


/* ---------- helpers ---------- */
private fun todayOnly(hourly: List<HourlyForecast>, today: LocalDate): List<HourlyForecast> =
    hourly.filter { it.time.toLocalDate() == today }

/* ---------- pieces ---------- */

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.End)
    }
}


@Composable
fun Daily7DayRow(daily: List<DailyForecast>, units: WeatherUnits?) {
    if (daily.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            daily.take(7).forEach { d ->
                DailyRowItem(
                    day = d.date.dayOfWeek.name.lowercase().replaceFirstChar { it.titlecase() },
                    high = "${d.highF.toInt()}°${units?.temperature ?: ""}",
                    low = "${d.lowF.toInt()}°${units?.temperature ?: ""}",
                    icon = d.icon
                )
            }
        }
    }
}

/* ---------- Previews ---------- */
@Preview(name = "7-day Tab", showBackground = true)
@Composable
private fun SevenDayTab_Preview() {
    MaterialTheme {
        SevenDayTab(
            weather = sampleWeather(),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(name = "7-day Row Only", showBackground = true)
@Composable
private fun Daily7DayRow_Preview() {
    MaterialTheme {
        Column(Modifier.padding(16.dp)) {
            Text("7-day", style = MaterialTheme.typography.titleMedium)
            Daily7DayRow(
                daily = sampleWeather().daily,
                units = sampleWeather().units
            )
        }
    }
}

@Preview(name = "Details", showBackground = true)
@Composable
private fun DetailsScreen_Preview() {
    val state = WeatherUiState(weather = sampleWeather(), isLoading = false)
    MaterialTheme {
        DetailsScreen(state = state, onBack = {})
    }
}

/*Function to generate some quick sample weather data we can display*/
private fun sampleWeather(): Weather {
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