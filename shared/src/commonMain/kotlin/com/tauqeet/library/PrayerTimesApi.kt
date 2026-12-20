package com.tauqeet.library

import com.tauqeet.library.prayers.CalculationMethod
import com.tauqeet.library.prayers.HighLatitudeRule
import com.tauqeet.library.prayers.Madhab
import com.tauqeet.library.prayers.RoundingStrategy
import com.tauqeet.library.prayers.computePrayerTimes as internalComputePrayerTimes
import com.tauqeet.library.time.dateToJulianDay
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport
import kotlinx.datetime.LocalDate

/**
 * Options for [calculatePrayerTimes].
 *
 * @property lat              Observer latitude in decimal degrees (−90.0 to 90.0).
 * @property lng              Observer longitude in decimal degrees (−180.0 to 180.0).
 * @property date             ISO 8601 date string (`"YYYY-MM-DD"`, e.g. `"2026-01-15"`).
 * @property method           Calculation method name. Default: `"KARACHI"`.
 * @property madhab           Asr shadow factor madhab. Default: `"HANAFI"`.
 * @property highLatitudeRule High-latitude adjustment rule. Default: `"MIDDLE_OF_NIGHT"`.
 * @property timezoneOffset   Hours offset from UTC (−12.0 to +14.0). Default: `0.0`.
 * @property elevationMeters  Observer elevation in meters. Default: `0.0`.
 * @property temperatureC     Ambient temperature in Celsius. Default: `10.0`.
 * @property pressureMbar     Atmospheric pressure in millibars. Default: `1010.0`.
 * @property roundingStrategy Rounding strategy. Default: `"FIQH_IHTIYAT"`.
 */
public data class PrayerTimesOptions(
    public val lat: Double,
    public val lng: Double,
    public val date: String,
    public val method: String = "KARACHI",
    public val madhab: String = "HANAFI",
    public val highLatitudeRule: String = "MIDDLE_OF_NIGHT",
    public val timezoneOffset: Double = 0.0,
    public val elevationMeters: Double = 0.0,
    public val temperatureC: Double = 10.0,
    public val pressureMbar: Double = 1010.0,
    public val roundingStrategy: String = "FIQH_IHTIYAT"
)

/**
 * Prayer times result in milliseconds since midnight in the requested [PrayerTimesOptions.timezoneOffset].
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
public data class PrayerTimesData(
    public val fajr: Double?,
    public val sunrise: Double?,
    public val dhahwaKubra: Double?,
    public val dhuhr: Double?,
    public val asr: Double?,
    public val maghrib: Double?,
    public val isha: Double?,
    public val status: String,
    public val method: String,
    public val madhab: String,
    public val highLatitudeRule: String
)

/**
 * Calculates Islamic prayer times for the given [options].
 *
 * Never throws; validation and calculation errors are returned in [TauqeetResult.error].
 */
public fun calculatePrayerTimes(options: PrayerTimesOptions): TauqeetResult<PrayerTimesData> {
    return try {
        val parsedDate = try {
            LocalDate.parse(options.date)
        } catch (e: Throwable) {
            return TauqeetResult(
                ok = false,
                error = TauqeetErrorInfo("INVALID_DATE", "Invalid ISO date '${options.date}': ${e.message}")
            )
        }

        val calcMethod = CalculationMethod.entries.firstOrNull {
            it.name == options.method && it != CalculationMethod.CUSTOM
        } ?: return TauqeetResult(
            ok = false,
            error = TauqeetErrorInfo("INVALID_METHOD", "Unknown calculation method: '${options.method}'.")
        )

        val madhabEnum = Madhab.entries.firstOrNull { it.name == options.madhab }
            ?: return TauqeetResult(
                ok = false,
                error = TauqeetErrorInfo("INVALID_MADHAB", "Unknown madhab: '${options.madhab}'.")
            )

        val ruleEnum = HighLatitudeRule.entries.firstOrNull { it.name == options.highLatitudeRule }
            ?: return TauqeetResult(
                ok = false,
                error = TauqeetErrorInfo("INVALID_HIGH_LATITUDE_RULE", "Unknown highLatitudeRule: '${options.highLatitudeRule}'.")
            )

        val roundingEnum = RoundingStrategy.entries.firstOrNull { it.name == options.roundingStrategy }
            ?: return TauqeetResult(
                ok = false,
                error = TauqeetErrorInfo("INVALID_ROUNDING_STRATEGY", "Unknown roundingStrategy: '${options.roundingStrategy}'.")
            )

        validateLatitude(options.lat)
        validateLongitude(options.lng)
        validateTimezoneOffset(options.timezoneOffset)
        validateElevation(options.elevationMeters)
        validateTemperature(options.temperatureC)
        validatePressure(options.pressureMbar)

        val jd = dateToJulianDay(parsedDate.year, parsedDate.monthNumber, parsedDate.dayOfMonth.toDouble())
        val raw = internalComputePrayerTimes(
            lat = options.lat,
            lng = options.lng,
            jd = jd,
            methodParams = calcMethod.params,
            methodName = calcMethod.name,
            madhab = madhabEnum,
            highLatRule = ruleEnum,
            elevationMeters = options.elevationMeters,
            temperatureC = options.temperatureC,
            pressureMbar = options.pressureMbar,
            includeAdvancedMetadata = false,
            roundingStrategy = roundingEnum
        )

        val offsetMs = (options.timezoneOffset * 3_600_000.0).toLong()
        fun shift(ms: Long?): Double? = ms?.let { (it + offsetMs).toDouble() }

        TauqeetResult(
            ok = true,
            value = PrayerTimesData(
                fajr = shift(raw.fajr),
                sunrise = shift(raw.sunrise),
                dhahwaKubra = shift(raw.dhahwaKubra),
                dhuhr = shift(raw.dhuhr),
                asr = shift(raw.asr),
                maghrib = shift(raw.maghrib),
                isha = shift(raw.isha),
                status = raw.status.name,
                method = raw.metadata?.method ?: calcMethod.name,
                madhab = raw.metadata?.madhab ?: madhabEnum.name,
                highLatitudeRule = raw.metadata?.highLatitudeRule ?: ruleEnum.name
            )
        )
    } catch (e: TauqeetException) {
        TauqeetResult(
            ok = false,
            error = TauqeetErrorInfo(e.errorCode.name, e.message ?: "Calculation error")
        )
    } catch (e: Throwable) {
        TauqeetResult(
            ok = false,
            error = TauqeetErrorInfo("UNKNOWN_ERROR", e.message ?: "Unknown error")
        )
    }
}

/**
 * Kotlin-only ergonomic overload accepting [LocalDate] and typed enums.
 */
public fun calculatePrayerTimes(
    lat: Double,
    lng: Double,
    date: LocalDate,
    method: CalculationMethod = CalculationMethod.KARACHI,
    madhab: Madhab = Madhab.HANAFI
): TauqeetResult<PrayerTimesData> = calculatePrayerTimes(
    PrayerTimesOptions(
        lat = lat,
        lng = lng,
        date = date.toString(),
        method = method.name,
        madhab = madhab.name
    )
)
