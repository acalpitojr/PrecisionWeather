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
import androidx.compose.ui.unit.dp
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
                StatRow("Sunset", current.sunset.format(timeFmt))

                // Add more as needed (feels like, etc.)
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
        Text("7-day", style = MaterialTheme.typography.titleMedium)
        Daily7DayRow(daily = weather.daily, units = weather.units)
    }
}

/* ---------- Small helpers ---------- */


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

private fun todayOnly(hourly: List<HourlyForecast>, today: LocalDate): List<HourlyForecast> =
    hourly.filter { it.time.toLocalDate() == today }


@Composable
fun Daily7DayRow(daily: List<DailyForecast>, units: WeatherUnits?) {
    if (daily.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Text("7-day", style = MaterialTheme.typography.titleMedium)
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

