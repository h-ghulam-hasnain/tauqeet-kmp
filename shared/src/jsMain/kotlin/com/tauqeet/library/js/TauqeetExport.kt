@file:JsExport
@file:Suppress("NON_EXPORTABLE_TYPE")

package com.tauqeet.library

import com.tauqeet.library.prayers.CalculationMethod
import com.tauqeet.library.prayers.prayerRequest
import kotlin.js.JsExport
import kotlin.js.Promise
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.promise
import kotlinx.datetime.LocalDate

/**
 * Result object returned by [calculatePrayerTimes].
 *
 * All time fields are milliseconds since midnight in the requested timezone (UTC for
 * [calculatePrayerTimes]), expressed as [Double] to remain representable in JavaScript
 * without precision loss. `null` indicates the event could not be computed (e.g., polar
 * night or continuous twilight) or that an error occurred (`status == "ERROR"`).
 */
@JsExport
public class PrayerTimesJsResult(
    public val fajr: Double?,
    public val sunrise: Double?,
    public val dhahwaKubra: Double?,
    public val dhuhr: Double?,
    public val asr: Double?,
    public val maghrib: Double?,
    public val isha: Double?,
    public val status: String?,
    public val method: String?,
    public val madhab: String?,
    public val highLatitudeRule: String?,
    public val errorMessage: String? = null
)

/**
 * Result object returned by [qiblaBearing].
 *
 * @property bearing       Bearing in decimal degrees (0.0 to 360.0, clockwise from True North),
 *                         or `null` if at the Ka'bah or if an error occurred.
 * @property status        `"SUCCESS"` or `"ERROR"`.
 * @property errorMessage  Human-readable error description, or `null` on success.
 */
@JsExport
public class QiblaJsResult(
    public val bearing: Double?,
    public val status: String,
    public val errorMessage: String? = null
)

/**
 * Computes Islamic prayer times and returns them as a JavaScript [Promise].
 *
 * Parses [isoDate] (e.g. `"2026-01-15"`) as a Gregorian [LocalDate], maps [method] to
 * [CalculationMethod] by enum ordinal (default `5` = `KARACHI`), and resolves with a
 * [PrayerTimesJsResult]. Validation and parsing errors are caught and returned with
 * `status = "ERROR"` and a non-null `errorMessage`.
 *
 * @param latitude   Observer's latitude in decimal degrees (-90.0 to 90.0).
 * @param longitude  Observer's longitude in decimal degrees (-180.0 to 180.0).
 * @param isoDate    Date in ISO 8601 `YYYY-MM-DD` format (e.g. `"2026-01-15"`).
 * @param method     Ordinal index of [CalculationMethod] (default `5` = `KARACHI`):
 *                   `0`=MWL, `1`=ISNA, `2`=EGYPT, `3`=MAKKAH, `4`=UMM_AL_QURA,
 *                   `5`=KARACHI, `6`=TEHRAN, `7`=JAFARI, `8`=GULF, `9`=DUBAI,
 *                   `10`=KUWAIT, `11`=QATAR, `12`=SINGAPORE, `13`=JAKIM, `14`=KEMENAG,
 *                   `15`=FRANCE, `16`=FRANCE_12, `17`=FRANCE_15, `18`=FRANCE_18,
 *                   `19`=TURKEY, `20`=UK_UNIFIED, `21`=NORTH_AFRICA, `22`=RUSSIA, `23`=ALGERIA.
 * @return A [Promise] resolving to [PrayerTimesJsResult].
 */
@JsExport
public fun calculatePrayerTimes(
    latitude: Double,
    longitude: Double,
    isoDate: String,
    method: Int = 5
): Promise<PrayerTimesJsResult> = GlobalScope.promise {
    try {
        val parsedDate = LocalDate.parse(isoDate)
        val calcMethod = CalculationMethod.entries.getOrNull(method)
            ?.takeIf { it != CalculationMethod.CUSTOM }
            ?: throw IllegalArgumentException(
                "Invalid calculation method index: $method. Must be in 0..${CalculationMethod.entries.size - 2}."
            )

        val result = Tauqeet(method = calcMethod).computePrayerTimes(
            prayerRequest {
                this.latitude = latitude
                this.longitude = longitude
                this.date = DateComponents(parsedDate.year, parsedDate.monthNumber, parsedDate.dayOfMonth)
                this.timeZoneOffset = 0.0
                calculation {
                    this.method = calcMethod
                }
            }
        )

        PrayerTimesJsResult(
            fajr = result.fajr?.toDouble(),
            sunrise = result.sunrise?.toDouble(),
            dhahwaKubra = result.dhahwaKubra?.toDouble(),
            dhuhr = result.dhuhr?.toDouble(),
            asr = result.asr?.toDouble(),
            maghrib = result.maghrib?.toDouble(),
            isha = result.isha?.toDouble(),
            status = result.status.name,
            method = result.metadata?.method ?: calcMethod.name,
            madhab = result.metadata?.madhab,
            highLatitudeRule = result.metadata?.highLatitudeRule,
            errorMessage = null
        )
    } catch (e: Throwable) {
        PrayerTimesJsResult(
            fajr = null,
            sunrise = null,
            dhahwaKubra = null,
            dhuhr = null,
            asr = null,
            maghrib = null,
            isha = null,
            status = "ERROR",
            method = null,
            madhab = null,
            highLatitudeRule = null,
            errorMessage = e.message ?: "Unknown error"
        )
    }
}

/**
 * Returns the Qibla bearing from the given location to the Ka'bah in Makkah.
 *
 * Validation errors are caught and returned in [QiblaJsResult] with `status = "ERROR"`
 * instead of throwing across the JavaScript boundary.
 *
 * @param lat  Observer's latitude in decimal degrees (-90.0 to 90.0).
 * @param lng  Observer's longitude in decimal degrees (-180.0 to 180.0).
 * @return [QiblaJsResult] containing `bearing`, `status`, and optional `errorMessage`.
 */
@JsExport
public fun qiblaBearing(lat: Double, lng: Double): QiblaJsResult {
    return try {
        val bearing = Tauqeet().qiblaBearing(lat, lng)
        QiblaJsResult(bearing = bearing, status = "SUCCESS", errorMessage = null)
    } catch (e: Throwable) {
        QiblaJsResult(bearing = null, status = "ERROR", errorMessage = e.message ?: "Unknown error")
    }
}
