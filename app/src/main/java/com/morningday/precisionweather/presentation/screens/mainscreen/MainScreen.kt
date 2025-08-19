// HomeScreen.kt
package com.morningday.precisionweather.presentation.screens.mainscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox   // ← NEW
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState // (optional, see note)
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningday.precisionweather.data.datasource.remote.model.Current
import com.morningday.precisionweather.data.datasource.remote.model.Daily
import com.morningday.precisionweather.data.datasource.remote.model.Hourly
import com.morningday.precisionweather.data.datasource.remote.model.Location
import com.morningday.precisionweather.data.datasource.remote.model.Units
import com.morningday.precisionweather.data.datasource.remote.model.WeatherResponse
import com.morningday.precisionweather.data.datasource.remote.model.toDomain
import com.morningday.precisionweather.domain.model.*
import com.morningday.precisionweather.presentation.composables.HourlyRow
import com.morningday.precisionweather.presentation.screens.WeatherUiState
import com.morningday.precisionweather.presentation.screens.detailsscreen.Daily7DayRow
import com.morningday.precisionweather.presentation.util.animatedConditionCardColors
import com.morningday.precisionweather.presentation.util.formatTemp
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit,
    onSeeDetails: () -> Unit
) {
    val weather = state.weather
    val locationName = weather?.location?.name ?: "—"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(locationName) },
                actions = { if (!state.isLoading) TextButton(onClick = onRefresh) { Text("Refresh") } }
            )
        },
        bottomBar = {
            if (weather != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 48.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(
                        onClick = onSeeDetails,
                        enabled = !state.isLoading,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(48.dp)
                    ) { Text("See details", style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    ) { inner ->
        if (weather == null && !state.isLoading) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(inner),
                contentAlignment = Alignment.Center
            ) {
                Button(onClick = onRefresh) { Text("Load weather") }
            }
        } else {
            val scroll = rememberScrollState()
            val refreshing = state.isLoading

            // You can use PullToRefreshBox without a custom state:
            PullToRefreshBox(
                isRefreshing = refreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = inner.calculateTopPadding() + 16.dp,
                        bottom = inner.calculateBottomPadding() + 16.dp
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CurrentCard(weather, state.isLoading)
                    HourlyRow(hourly = weather?.hourly.orEmpty(), units = weather?.units)

                    // Updated text under 7-day…
                    val updatedText = weather?.current?.time
                        ?.format(DateTimeFormatter.ofPattern("h:mm a"))
                        ?.let { "Updated $it" }
                        .orEmpty()

                    if (updatedText.isNotEmpty()) {
                        Text(
                            updatedText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

/* ----------------------- Pieces ----------------------- */

@Composable
fun CurrentCard(
    weather: Weather?,
    isLoading: Boolean
) {
    val icon = weather?.current?.icon
    Card(
        Modifier.fillMaxWidth(),
        colors = animatedConditionCardColors(icon)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading && weather == null) {
                CircularProgressIndicator()
                return@Column
            }

            val current = weather?.current
            val units = weather?.units

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = current?.let { formatTemp(it.tempF, it.tempC, units) } ?: "—",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.width(12.dp))
                Icon(
                    imageVector = if ((current?.icon ?: "sunny") == "sunny")
                        Icons.Filled.WbSunny else Icons.Filled.Cloud,
                    contentDescription = null,
                    modifier = Modifier.size(40.dp)
                )
            }

            if (!current?.condition.isNullOrBlank()) {
                Text(
                    current!!.condition,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            current?.let {
                Text(
                    "Feels like ${formatTemp(it.feelsLikeF, it.feelsLikeC, units)}",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}


/*previews*/
@Preview(name = "CurrentCard", showBackground = true)
@Composable
private fun CurrentCard_Preview() {
    MaterialTheme {
        CurrentCard(weather = sampleWeather(), isLoading = false)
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

@Preview(name = "Home – Phone", showBackground = true)
@Composable
private fun HomeScreen_Preview() {
    MaterialTheme {
        HomeScreen(
            state = WeatherUiState(weather = sampleWeather(), isLoading = false),
            onRefresh = {},
            onSeeDetails = {}
        )
    }
}
