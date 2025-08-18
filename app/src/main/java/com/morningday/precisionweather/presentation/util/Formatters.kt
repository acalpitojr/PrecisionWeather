package com.morningday.precisionweather.presentation.util

import com.morningday.precisionweather.domain.model.WeatherUnits
import kotlin.math.roundToInt


/*adding some formatters here because of difference units for temp and speed*/
fun formatTemp(f: Double, c: Double, units: WeatherUnits?): String {
    val useC = units?.temperature?.equals("C", ignoreCase = true) == true
    val value = if (useC) c else f
    val suffix = if (useC) "C" else "F"
    return "${value.roundToInt()}°$suffix"
}

fun formatWind(mph: Double, kph: Double, units: WeatherUnits?): String {
    val useKph = units?.wind?.equals("kph", ignoreCase = true) == true
    val value = if (useKph) kph else mph
    val suffix = if (useKph) "kph" else "mph"
    return "${value.roundToInt()} $suffix"
}