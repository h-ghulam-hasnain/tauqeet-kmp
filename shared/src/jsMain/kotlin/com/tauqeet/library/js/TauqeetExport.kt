package com.tauqeet.library.js

import com.tauqeet.library.PrayerTimesData
import com.tauqeet.library.PrayerTimesOptions
import com.tauqeet.library.QiblaData
import com.tauqeet.library.QiblaOptions
import com.tauqeet.library.TauqeetResult
import com.tauqeet.library.calculatePrayerTimes
import com.tauqeet.library.qiblaDirection
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlin.js.JsName

/**
 * Calculates Islamic prayer times for the given [options].
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
@JsName("calculatePrayerTimes")
public fun calculatePrayerTimesJs(options: JsPrayerTimesOptions): TauqeetResult<PrayerTimesData> {
    return calculatePrayerTimes(
        PrayerTimesOptions(
            lat = options.lat,
            lng = options.lng,
            date = options.date,
            method = options.method ?: "KARACHI",
            madhab = options.madhab ?: "HANAFI",
            highLatitudeRule = options.highLatitudeRule ?: "MIDDLE_OF_NIGHT",
            timezoneOffset = options.timezoneOffset ?: 0.0,
            elevationMeters = options.elevationMeters ?: 0.0,
            temperatureC = options.temperatureC ?: 10.0,
            pressureMbar = options.pressureMbar ?: 1010.0,
            roundingStrategy = options.roundingStrategy ?: "FIQH_IHTIYAT"
        )
    )
}

/**
 * Calculates the Qibla bearing and distance to the Kaaba for the given [options].
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
@JsName("qiblaDirection")
public fun qiblaDirectionJs(options: JsQiblaOptions): TauqeetResult<QiblaData> {
    return qiblaDirection(QiblaOptions(lat = options.lat, lng = options.lng))
}
