package com.morningday.precisionweather.presentation.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

/*todo it would be nice if all icon strings were known from the api, that we we can be complete.*/
fun weatherImageVector(icon: String?): ImageVector = when (icon?.lowercase()) {
    "sunny" -> Icons.Filled.WbSunny
    "partly_cloudy" -> Icons.Filled.WbCloudy
    "cloudy" -> Icons.Filled.Cloud
    "rain" -> Icons.Filled.Umbrella
    "thunder" -> Icons.Filled.Thunderstorm
    else -> Icons.Filled.Cloud // fallback
}