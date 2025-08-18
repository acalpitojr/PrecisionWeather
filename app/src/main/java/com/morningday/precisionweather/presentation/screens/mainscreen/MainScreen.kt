// HomeScreen.kt
package com.morningday.precisionweather.presentation.screens.mainscreen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningday.precisionweather.domain.model.*
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MainScreenUiState,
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
        }
    ) { inner ->
        if (weather == null && !state.isLoading) {
            Box(Modifier.fillMaxSize().padding(inner), contentAlignment = Alignment.Center) {
                Button(onClick = onRefresh) { Text("Load weather") }
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(inner)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Current conditions card
                CurrentCard(weather, state.isLoading)

                // Hourly row
                HourlyRow(hourly = weather?.hourly.orEmpty(), units = weather?.units)

                // Push CTA to the bottom
                Spacer(Modifier.weight(1f))

                // See details CTA
                OutlinedButton(
                    onClick = onSeeDetails,
                    enabled = !state.isLoading,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(48.dp)
                ) { Text("See details", style = MaterialTheme.typography.titleMedium) }

                // Updated time (centered)
                val updatedText = weather?.current?.time
                    ?.format(DateTimeFormatter.ofPattern("h:mm a"))
                    ?.let { "Updated $it" } ?: ""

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

/* ----------------------- Pieces ----------------------- */

@Composable
fun CurrentCard(
    weather: Weather?,
    isLoading: Boolean
) {
    Card(Modifier.fillMaxWidth()) {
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = if ((current?.icon ?: "sunny") == "sunny")
                        Icons.Filled.WbSunny else Icons.Filled.Cloud,
                    contentDescription = null
                )
                Text(
                    text = current?.let { "${it.tempF.toInt()}°${units?.temperature ?: ""}" } ?: "—",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (!current?.condition.isNullOrBlank()) {
                Text(current!!.condition, style = MaterialTheme.typography.titleMedium)
            }
            current?.let {
                Text(
                    "Feels like ${it.feelsLikeF.toInt()}°${units?.temperature ?: ""}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun HourlyRow(hourly: List<HourlyForecast>, units: WeatherUnits?) {
    if (hourly.isEmpty()) return
    val hourFmt = DateTimeFormatter.ofPattern("h a", Locale.getDefault())

    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Text("Hourly today", style = MaterialTheme.typography.titleMedium)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(hourly.take(8)) { h ->
                HourCell(
                    time = h.time.format(hourFmt),
                    temp = "${h.tempF.toInt()}°${units?.temperature ?: ""}",
                    icon = h.icon
                )
            }
        }
    }
}

@Composable
fun HourCell(time: String, temp: String, icon: String) {
    Column(
        modifier = Modifier.width(72.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(time, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
        Icon(
            imageVector = if (icon == "sunny") Icons.Filled.WbSunny else Icons.Filled.Cloud,
            contentDescription = null
        )
        Text(temp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}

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

@Composable
fun DailyRowItem(day: String, high: String, low: String, icon: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(day, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(
            imageVector = if (icon == "sunny") Icons.Filled.WbSunny else Icons.Filled.Cloud,
            contentDescription = null,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Text(
            "$high / $low",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 96.dp)
        )
    }
}
