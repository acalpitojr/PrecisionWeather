package com.morningday.precisionweather.presentation.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.morningday.precisionweather.domain.model.HourlyForecast
import com.morningday.precisionweather.domain.model.WeatherUnits
import com.morningday.precisionweather.presentation.util.weatherImageVector
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale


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
            imageVector = weatherImageVector(icon),
            contentDescription = null
        )
        Text(temp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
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
            imageVector = weatherImageVector(icon),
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


/*------Previews*/
@Preview(name = "HourlyRow", showBackground = true)
@Composable
private fun HourlyRow_Preview() {
    MaterialTheme {
        Column(Modifier.padding(16.dp)) {
            HourlyRow(
                hourly = sampleHourly(),
                units = sampleUnits()
            )
        }
    }
}

@Preview(name = "HourCell", showBackground = true)
@Composable
private fun HourCell_Preview() {
    MaterialTheme {
        HourCell(time = "1 PM", temp = "72°F", icon = "sunny")
    }
}

@Preview(name = "DailyRowItem", showBackground = true)
@Composable
private fun DailyRowItem_Preview() {
    MaterialTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DailyRowItem(day = "Monday", high = "95°F", low = "68°F", icon = "rain")
            DailyRowItem(day = "Tuesday", high = "95°F", low = "68°F", icon = "thunder")
            DailyRowItem(day = "Wednesday", high = "95°F", low = "68°F", icon = "cloudy")
            DailyRowItem(day = "Thursday", high = "95°F", low = "68°F", icon = "sunny")
            DailyRowItem(day = "Friday", high = "93°F", low = "67°F", icon = "partly_cloudy")
        }
    }
}

// --- Preview helpers -----------------------------------------

private fun sampleHourly(): List<HourlyForecast> {
    val zone = ZoneId.of("America/Phoenix")
    val now = OffsetDateTime.now(zone).withSecond(0).withNano(0)
    return listOf(
        HourlyForecast(now, 72.0, 22.2, "Sunny", "sunny"),
        HourlyForecast(now.plusHours(1), 73.0, 22.8, "Partly cloudy", "partly_cloudy"),
        HourlyForecast(now.plusHours(2), 74.0, 23.3, "Cloudy", "cloudy"),
        HourlyForecast(now.plusHours(3), 75.0, 23.9, "Thunder Storms", "thunder"),
        HourlyForecast(now.plusHours(4), 76.0, 24.4, "Rain", "rain"),
        HourlyForecast(now.plusHours(5), 77.0, 25.0, "Sunny", "sunny"),
        HourlyForecast(now.plusHours(6), 78.0, 25.6, "Sunny", "sunny"),
        HourlyForecast(now.plusHours(7), 79.0, 26.1, "Partly cloudy", "partly_cloudy"),
    )
}

private fun sampleUnits() = WeatherUnits(
    temperature = "F",
    wind = "mph"
)