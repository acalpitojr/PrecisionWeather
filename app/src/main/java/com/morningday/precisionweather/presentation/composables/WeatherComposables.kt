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
import androidx.compose.ui.unit.dp
import com.morningday.precisionweather.domain.model.HourlyForecast
import com.morningday.precisionweather.domain.model.WeatherUnits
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
            imageVector = if (icon == "sunny") Icons.Filled.WbSunny else Icons.Filled.Cloud,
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