package com.morningday.precisionweather.presentation.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.morningday.precisionweather.R

class WeatherSoundPlayer(private val context: Context) {
    private var player: MediaPlayer? = null

    fun playFor(icon: String?) {
        val res = resFor(icon) ?: return

        // stop any previous playback
        player?.run {
            try { stop() } catch (_: Throwable) {}
            release()
        }

        player = MediaPlayer.create(context, res).apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION) // or USAGE_MEDIA
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            setOnCompletionListener {
                it.release()
                if (player === it) player = null
            }
            start()
        }
    }

    fun stop() {
        player?.run {
            try { stop() } catch (_: Throwable) {}
            release()
        }
        player = null
    }
}

@RawRes
private fun resFor(icon: String?): Int? = when (icon?.lowercase()) {
    "sunny"         -> R.raw.sfx_sunny
    "partly_cloudy" -> R.raw.sfx_partly_cloudy
    "cloudy"        -> R.raw.sfx_cloudy
    "rain"          -> R.raw.sfx_rain
    "thunder"       -> R.raw.sfx_thunder
    else            -> null
}
