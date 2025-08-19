package com.morningday.precisionweather.presentation.util

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.MaterialTheme

// Light/Dark swatches (tweak to taste)
private val SunnyLight   = Color(0xFFFFF59D) // yellow 200
private val SunnyDark    = Color(0xFFFBC02D) // amber 700

private val PartlyLight  = Color(0xFFFFE082) // amber 200
private val PartlyDark   = Color(0xFFFFB300) // amber 600

private val CloudyLight  = Color(0xFFB0BEC5) // blue gray 200
private val CloudyDark   = Color(0xFF546E7A) // blue gray 700

private val RainLight    = Color(0xFF90CAF9) // blue 200
private val RainDark     = Color(0xFF1E88E5) // blue 600

private val ThunderLight = Color(0xFFB39DDB) // deep purple 200
private val ThunderDark  = Color(0xFF7E57C2) // deep purple 500

@Composable
private fun containerForCondition(icon: String?): Color {
    val dark = isSystemInDarkTheme()
    return when (icon?.lowercase()) {
        "sunny"          -> if (dark) SunnyDark else SunnyLight
        "partly_cloudy"  -> if (dark) PartlyDark else PartlyLight
        "cloudy"         -> if (dark) CloudyDark else CloudyLight
        "rain"           -> if (dark) RainDark else RainLight
        "thunder"        -> if (dark) ThunderDark else ThunderLight
        else             -> MaterialTheme.colorScheme.surfaceVariant
    }
}

@Composable
private fun contentOn(color: Color): Color =
    if (color.luminance() > 0.5f) Color(0xFF1A1C1E) /* near onLight */ else Color.White

@Composable
fun animatedConditionCardColors(icon: String?): CardColors {
    val target = containerForCondition(icon)
    val animated = animateColorAsState(targetValue = target, animationSpec = tween(400), label = "cardColor")
    val content = contentOn(animated.value)
    return CardDefaults.cardColors(containerColor = animated.value, contentColor = content)
}
