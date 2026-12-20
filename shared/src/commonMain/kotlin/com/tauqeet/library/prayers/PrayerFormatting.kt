package com.tauqeet.library.prayers

import com.tauqeet.library.toTimeString
import com.tauqeet.library.toTimeStringShort

/**
 * Formats a prayer time (in ms since midnight) into a time string.
 */
public fun Long.formatTime(pattern: String = "HH:mm"): String {
    val totalSeconds = (this / 1000.0).let { if (it < 0) 0.0 else it }.toLong()
    val normalizedSeconds = ((totalSeconds % 86400) + 86400) % 86400
    val hours24 = (normalizedSeconds / 3600).toInt()
    val minutes = ((normalizedSeconds % 3600) / 60).toInt()
    val seconds = (normalizedSeconds % 60).toInt()

    val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
    val hours12 = if (hours24 % 12 == 0) 12 else hours24 % 12
    val ampm = if (hours24 < 12) "AM" else "PM"

    return when (pattern.lowercase()) {
        "12h", "hh:mm a" -> "${pad(hours12)}:${pad(minutes)} $ampm"
        "hh:mm:ss a" -> "${pad(hours12)}:${pad(minutes)}:${pad(seconds)} $ampm"
        "24h", "hh:mm" -> "${pad(hours24)}:${pad(minutes)}"
        "hh:mm:ss" -> "${pad(hours24)}:${pad(minutes)}:${pad(seconds)}"
        "hh:mm:ss.sss" -> {
            val millis = ((this % 1000) + 1000) % 1000
            "${pad(hours24)}:${pad(minutes)}:${pad(seconds)}.${millis.toString().padStart(3, '0')}"
        }
        else -> "${pad(hours24)}:${pad(minutes)}"
    }
}

/**
 * Formats a prayer time (in ms since midnight) into a time string.
 */
public fun Double.formatTime(pattern: String = "HH:mm:ss.SSS"): String = toLong().formatTime(pattern)

/**
 * Formats all calculated prayer times in [PrayerTimesResult] into a map of prayer name -> formatted string.
 */
internal fun PrayerTimesResult.format(pattern: String = "HH:mm"): Map<String, String?> {
    return mapOf(
        "fajr" to fajr?.formatTime(pattern),
        "sunrise" to sunrise?.formatTime(pattern),
        "dhahwaKubra" to dhahwaKubra?.formatTime(pattern),
        "dhuhr" to dhuhr?.formatTime(pattern),
        "asr" to asr?.formatTime(pattern),
        "maghrib" to maghrib?.formatTime(pattern),
        "isha" to isha?.formatTime(pattern)
    )
}
