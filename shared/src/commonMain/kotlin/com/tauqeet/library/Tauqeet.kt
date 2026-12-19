package com.tauqeet.library

import com.tauqeet.library.prayers.CalculationMethod
import com.tauqeet.library.prayers.HighLatitudeRule
import com.tauqeet.library.prayers.Madhab
import com.tauqeet.library.prayers.PrayerRequest
import com.tauqeet.library.prayers.PrayerTimesResult
import com.tauqeet.library.prayers.ResolutionInfo
import com.tauqeet.library.prayers.RoundingStrategy
import com.tauqeet.library.prayers.SolverKind
import com.tauqeet.library.prayers.computePrayerTimes as internalComputePrayerTimes
import com.tauqeet.library.prayers.prayerRequest
import com.tauqeet.library.qibla.bearingToMecca
import com.tauqeet.library.qibla.tauqeetQibla
import com.tauqeet.library.qibla.QiblaResult
import com.tauqeet.library.time.dateToJulianDay
import kotlin.math.roundToLong
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
// SafeResult is in the same package; no import needed

public data class DateComponents(public val year: Int, public val month: Int, public val day: Int)

/**
 * The main entry point for the Tauqeet library.
 *
 * Create one instance per user configuration and reuse it for daily calculations.
 * All optional constructor parameters have sensible defaults and are validated on
 * construction — a [TauqeetException] is thrown immediately if any value is out of range.
 *
 * @param method              The Islamic authority convention for Fajr/Isha angles.
 *                            Default: [CalculationMethod.KARACHI]
 * @param madhab              The juristic school for the Asr shadow-length multiplier.
 *                            Default: [Madhab.HANAFI]
 * @param highLatitudeRule    Fallback estimation strategy for sub-polar / polar regions.
 *                            Default: [HighLatitudeRule.MIDDLE_OF_NIGHT]
 * @param elevationMeters     Observer's altitude above sea level in metres (range: −500 to 9000).
 *                            Affects the atmospheric dip and therefore Sunrise/Sunset timing.
 *                            Default: 0.0
 * @param temperatureC        Ambient temperature in Celsius (range: −90 to 80).
 *                            Affects atmospheric refraction near the horizon.
 *                            Default: 10.0
 * @param pressureMbar        Atmospheric pressure in millibars (range: 100 to 1100).
 *                            Affects atmospheric refraction near the horizon.
 *                            Default: 1010.0
 * @param customMethodParams  Override the angles and intervals of [method] with fully custom
 *                            values.  When non-null, [method] is ignored for angle computation
 *                            but its name is replaced by "CUSTOM" in metadata.
 *                            Default: null
 *
 * @throws TauqeetException if any parameter is outside its valid range.
 */
public class Tauqeet @Throws(TauqeetException::class) constructor(
    public val method: CalculationMethod = CalculationMethod.KARACHI,
    public val madhab: Madhab = Madhab.HANAFI,
    public val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    public val elevationMeters: Double = 0.0,
    public val temperatureC: Double = 10.0,
    public val pressureMbar: Double = 1010.0,
    public val customMethodParams: com.tauqeet.library.prayers.CalculationMethodParameters? = null,
    public val roundingStrategy: RoundingStrategy = RoundingStrategy.FIQH_IHTIYAT
) {
    // Validate constructor-level environmental parameters immediately on construction.
    init {
        validateElevation(elevationMeters)
        validateTemperature(temperatureC)
        validatePressure(pressureMbar)
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Prayer Times
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Computes the Islamic prayer times for a given date and geographical location.
     *
     * The internal engine always works in **UTC**. When [timezoneOffset] is omitted
     * (or explicitly set to `0.0`), the returned millisecond timestamps are relative
     * to UTC midnight. Pass the observer's local UTC offset to receive local-time
     * millisecond values instead.
     *
     * @param year              The Gregorian year (must be ≥ 1).
     * @param month             The Gregorian month (1–12).
     * @param day               The day of the month (1–28/29/30/31 depending on the month).
     * @param lat               Observer's latitude in decimal degrees (−90.0 to 90.0).
     *                          **Required.**
     * @param lng               Observer's longitude in decimal degrees (−180.0 to 180.0).
     *                          **Required.**
     * @param timezoneOffset    Hours offset from UTC (−12.0 to +14.0).
     *                          Use decimal fractions for non-whole offsets:
     *                          `5.5` = UTC+5:30 (India), `5.75` = UTC+5:45 (Nepal).
     *                          **Optional. Default: 0.0 (UTC).**
     *                          When omitted, all returned times are in UTC.
     * @param includeAdvancedMetadata  When `true`, populates [PrayerTimesResult.astronomicalMetadata]
     *                          with per-event VSOP87 solver variables (declination, equation of time,
     *                          refraction, etc.). Slightly increases allocation cost.
     *                          **Optional. Default: false.**
     *
     * @return [PrayerTimesResult] where each time field is milliseconds since midnight
     *         in the requested timezone (UTC when [timezoneOffset] = 0.0).
     *
     * @throws TauqeetException if any input parameter is outside its valid range.
     * @deprecated Use the unified DSL `prayerRequest { … }` overload instead.
     */
    @Deprecated(
        message = "Use the unified DSL prayerRequest { ... } overload instead.",
        replaceWith = ReplaceWith(
            "computePrayerTimes(prayerRequest { latitude = lat; longitude = lng; date = DateComponents(year, month, day); timeZoneOffset = timezoneOffset; includeAdvancedMetadata = includeAdvancedMetadata })"
        )
    )
    @Throws(TauqeetException::class)
    public fun computePrayerTimes(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lng: Double,
        timezoneOffset: Double = 0.0,
        includeAdvancedMetadata: Boolean = false
    ): PrayerTimesResult = computePrayerTimes(
        prayerRequest {
            this.latitude = lat
            this.longitude = lng
            this.date = DateComponents(year, month, day)
            this.timeZoneOffset = timezoneOffset
            this.includeAdvancedMetadata = includeAdvancedMetadata
            calculation {
                method = this@Tauqeet.method
                madhab = this@Tauqeet.madhab
                highLatitudeRule = this@Tauqeet.highLatitudeRule
                elevationMeters = this@Tauqeet.elevationMeters
                temperatureC = this@Tauqeet.temperatureC
                pressureMbar = this@Tauqeet.pressureMbar
                customMethodParams = this@Tauqeet.customMethodParams
                roundingStrategy = this@Tauqeet.roundingStrategy
            }
        }
    )

    /**
     * Convenience overload that accepts a [DateComponents] object instead of three integers.
     *
     * All parameter contracts are identical to the primary [computePrayerTimes] overload.
     *
     * @param date               Date as a [DateComponents] value.
     * @param lat                Observer's latitude in decimal degrees (−90.0 to 90.0).
     * @param lng                Observer's longitude in decimal degrees (−180.0 to 180.0).
     * @param timezoneOffset     Hours offset from UTC (−12.0 to +14.0). Default: 0.0.
     * @param includeAdvancedMetadata  When `true`, populates astronomical metadata. Default: false.
     * @return [PrayerTimesResult] with millisecond timestamps.
     * @throws TauqeetException if any input parameter is outside its valid range.
     * @deprecated Use the unified DSL `prayerRequest { … }` overload instead.
     */
    @Deprecated(
        message = "Use the unified DSL prayerRequest { ... } overload instead.",
        replaceWith = ReplaceWith(
            "computePrayerTimes(prayerRequest { latitude = lat; longitude = lng; date = date; timeZoneOffset = timezoneOffset; includeAdvancedMetadata = includeAdvancedMetadata })"
        )
    )
    @Throws(TauqeetException::class)
    public fun computePrayerTimes(
        date: DateComponents,
        lat: Double,
        lng: Double,
        timezoneOffset: Double = 0.0,
        includeAdvancedMetadata: Boolean = false
    ): PrayerTimesResult = computePrayerTimes(
        prayerRequest {
            this.latitude = lat
            this.longitude = lng
            this.date = date
            this.timeZoneOffset = timezoneOffset
            this.includeAdvancedMetadata = includeAdvancedMetadata
            calculation {
                method = this@Tauqeet.method
                madhab = this@Tauqeet.madhab
                highLatitudeRule = this@Tauqeet.highLatitudeRule
                elevationMeters = this@Tauqeet.elevationMeters
                temperatureC = this@Tauqeet.temperatureC
                pressureMbar = this@Tauqeet.pressureMbar
                customMethodParams = this@Tauqeet.customMethodParams
                roundingStrategy = this@Tauqeet.roundingStrategy
            }
        }
    )

    /**
     * Computes the Islamic prayer times from a fully-configured [PrayerRequest].
     *
     * This is the **preferred** overload. Build a request using the type-safe DSL:
     * ```kotlin
     * val result = tauqeet.computePrayerTimes(prayerRequest {
     *     latitude = 24.4539; longitude = 54.3773
     *     date = DateComponents(2026, 1, 15)
     *     timeZoneOffset = 4.0
     *     calculation { method = CalculationMethod.DUBAI }
     * })
     * ```
     *
     * @param request A [PrayerRequest] containing location, date, timezone, and calculation parameters.
     * @return [PrayerTimesResult] where each time field is milliseconds since midnight
     *         in the requested timezone.
     * @throws TauqeetException if any input parameter inside the request is outside its valid range.
     */
    @Throws(TauqeetException::class)
    public fun computePrayerTimes(request: PrayerRequest): PrayerTimesResult {
        val jd = dateToJulianDay(request.date.year, request.date.month, request.date.day.toDouble())
        val paramsToUse = request.calculationParameters.customMethodParams ?: request.calculationParameters.method.params
        val methodName = if (request.calculationParameters.customMethodParams != null) "CUSTOM" else request.calculationParameters.method.name

        val rawResult = internalComputePrayerTimes(
            request.latitude, request.longitude, jd, paramsToUse, methodName,
            request.calculationParameters.madhab, request.calculationParameters.highLatitudeRule,
            request.calculationParameters.elevationMeters, request.calculationParameters.temperatureC, request.calculationParameters.pressureMbar,
            request.includeAdvancedMetadata, request.calculationParameters.roundingStrategy
        )

        val tzOffsetMs = (request.timeZoneOffset * 3600000.0).roundToLong()
        val msPerDay = 86400000L

        return PrayerTimesResult(
            fajr = rawResult.fajr?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            sunrise = rawResult.sunrise?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            dhahwaKubra = rawResult.dhahwaKubra?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            dhuhr = rawResult.dhuhr?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            asr = rawResult.asr?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            maghrib = rawResult.maghrib?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            isha = rawResult.isha?.let { (((it + tzOffsetMs) % msPerDay) + msPerDay) % msPerDay },
            metadata = rawResult.metadata,
            astronomicalMetadata = rawResult.astronomicalMetadata,
            flags = rawResult.flags,
            resolutionInfo = rawResult.resolutionInfo ?: resolveResolutionInfo(request)
        )
    }

    private fun resolveResolutionInfo(request: PrayerRequest): ResolutionInfo =
        ResolutionInfo(solver = SolverKind.NORMAL, ruleApplied = request.calculationParameters.highLatitudeRule)

    // ─────────────────────────────────────────────────────────────────────────
    // Qibla
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Computes the precise Qibla bearing from a given location to the Kaaba (Mecca)
     * using the WGS-84 Vincenty Inverse formula, with an automatic Spherical Law of
     * Cosines fallback for near-antipodal positions.
     *
     * @param lat Observer's latitude in decimal degrees (−90.0 to 90.0). **Required.**
     * @param lng Observer's longitude in decimal degrees (−180.0 to 180.0). **Required.**
     * @return A [QiblaResult] containing `bearing` (degrees from True North) and
     *         `distanceKm`, or `null` if the observer is at the Kaaba (distance < 1 m).
     *
     * @throws TauqeetException if [lat] or [lng] is out of range.
     */
    @Throws(TauqeetException::class)
    public fun qiblaDirection(lat: Double, lng: Double): QiblaResult? {
        validateLatitude(lat)
        validateLongitude(lng)
        return tauqeetQibla(lat, lng)
    }

    /**
     * Returns only the Qibla bearing in degrees from True North.
     * Backward-compatible alias for [qiblaDirection].
     *
     * @param lat Observer's latitude in decimal degrees (−90.0 to 90.0). **Required.**
     * @param lng Observer's longitude in decimal degrees (−180.0 to 180.0). **Required.**
     * @return Bearing in degrees, or `null` if the observer is at the Kaaba.
     *
     * @throws TauqeetException if [lat] or [lng] is out of range.
     */
    @Throws(TauqeetException::class)
    public fun qiblaBearing(lat: Double, lng: Double): Double? {
        validateLatitude(lat)
        validateLongitude(lng)
        return bearingToMecca(lat, lng)
    }

    /**
     * Computes prayer times without throwing exceptions.
     *
     * Returns [SafeResult.Success] with the [PrayerTimesResult] on success, or
     * [SafeResult.Failure] with the [TauqeetErrorCode] and message on validation failure.
     * Use this when you prefer pattern-matching over try/catch.
     *
     * @param request A [PrayerRequest] containing location, date, timezone, and calculation parameters.
     * @return [SafeResult.Success] on success, [SafeResult.Failure] on validation error.
     * @see computePrayerTimes for the throwing variant.
     */
    public fun computePrayerTimesSafe(request: PrayerRequest): SafeResult<PrayerTimesResult> {
        return try {
            SafeResult.Success(computePrayerTimes(request))
        } catch (e: TauqeetException) {
            SafeResult.Failure(e.errorCode, e.message ?: "Unknown error", e)
        }
    }

    /**
     * Computes prayer times without throwing exceptions, accepting a DSL builder block.
     *
     * This variant also catches validation errors that occur during the construction
     * of the [PrayerRequest] itself (e.g., invalid latitude set inside the builder).
     *
     * @param builder A lambda with receiver on [PrayerRequestBuilder][com.tauqeet.library.prayers.PrayerRequestBuilder]
     *                that configures the request.
     * @return [SafeResult.Success] on success, [SafeResult.Failure] on validation error.
     * @see computePrayerTimesSafe for the overload accepting a pre-built [PrayerRequest].
     */
    public fun computePrayerTimesSafe(builder: com.tauqeet.library.prayers.PrayerRequestBuilder.() -> Unit): SafeResult<PrayerTimesResult> {
        return try {
            SafeResult.Success(computePrayerTimes(prayerRequest(builder)))
        } catch (e: TauqeetException) {
            SafeResult.Failure(e.errorCode, e.message ?: "Unknown error", e)
        }
    }

    /**
     * Convenience overload accepting a [LocalDate] instead of year/month/day integers.
     *
     * @param date               A kotlinx-datetime [LocalDate].
     * @param lat                Observer's latitude in decimal degrees (−90.0 to 90.0).
     * @param lng                Observer's longitude in decimal degrees (−180.0 to 180.0).
     * @param timezoneOffset     Hours offset from UTC (−12.0 to +14.0). Default: 0.0.
     * @param includeAdvancedMetadata  When `true`, populates astronomical metadata. Default: false.
     * @return [PrayerTimesResult] with millisecond timestamps.
     * @throws TauqeetException if any input parameter is outside its valid range.
     */
    @Throws(TauqeetException::class)
    public fun computePrayerTimes(
        date: LocalDate,
        lat: Double,
        lng: Double,
        timezoneOffset: Double = 0.0,
        includeAdvancedMetadata: Boolean = false
    ): PrayerTimesResult = computePrayerTimes(prayerRequest {
        this.latitude = lat
        this.longitude = lng
        this.date = DateComponents(date.year, date.monthNumber, date.dayOfMonth)
        this.timeZoneOffset = timezoneOffset
        this.includeAdvancedMetadata = includeAdvancedMetadata
        calculation {
            method = this@Tauqeet.method
            madhab = this@Tauqeet.madhab
            highLatitudeRule = this@Tauqeet.highLatitudeRule
            elevationMeters = this@Tauqeet.elevationMeters
            temperatureC = this@Tauqeet.temperatureC
            pressureMbar = this@Tauqeet.pressureMbar
            customMethodParams = this@Tauqeet.customMethodParams
            roundingStrategy = this@Tauqeet.roundingStrategy
        }
    })

    /**
     * Convenience overload accepting a kotlinx-datetime [Instant].
     *
     * The date is derived by converting the instant to a [LocalDate] in UTC.
     *
     * @param instant            A point in time from which the Gregorian date is extracted (UTC).
     * @param lat                Observer's latitude in decimal degrees (−90.0 to 90.0).
     * @param lng                Observer's longitude in decimal degrees (−180.0 to 180.0).
     * @param timezoneOffset     Hours offset from UTC (−12.0 to +14.0). Default: 0.0.
     * @param includeAdvancedMetadata  When `true`, populates astronomical metadata. Default: false.
     * @return [PrayerTimesResult] with millisecond timestamps.
     * @throws TauqeetException if any input parameter is outside its valid range.
     */
    @Throws(TauqeetException::class)
    public fun computePrayerTimes(
        instant: Instant,
        lat: Double,
        lng: Double,
        timezoneOffset: Double = 0.0,
        includeAdvancedMetadata: Boolean = false
    ): PrayerTimesResult {
        val date = instant.toLocalDateTime(TimeZone.UTC).date
        return computePrayerTimes(date, lat, lng, timezoneOffset, includeAdvancedMetadata)
    }
}

/**
 * Top-level convenience function for quick, one-off prayer-time calculations.
 *
 * Creates a default [Tauqeet] instance and delegates to [Tauqeet.computePrayerTimes].
 *
 * @param request A [PrayerRequest] containing location, date, timezone, and calculation parameters.
 * @return [PrayerTimesResult] with millisecond timestamps.
 * @throws TauqeetException if any input parameter is outside its valid range.
 */
@Throws(TauqeetException::class)
public fun getPrayerTimes(request: PrayerRequest): PrayerTimesResult = Tauqeet().computePrayerTimes(request)

/**
 * Top-level convenience function for safe, one-off calculations.
 *
 * Creates a default [Tauqeet] instance and delegates to [Tauqeet.computePrayerTimesSafe].
 *
 * @param request A [PrayerRequest] containing location, date, timezone, and calculation parameters.
 * @return [SafeResult.Success] on success, [SafeResult.Failure] on validation error.
 */
public fun getPrayerTimesSafe(request: PrayerRequest): SafeResult<PrayerTimesResult> = Tauqeet().computePrayerTimesSafe(request)

/**
 * Top-level convenience function for safe, one-off calculations using a DSL builder block.
 *
 * Creates a default [Tauqeet] instance and delegates to [Tauqeet.computePrayerTimesSafe].
 *
 * @param builder A lambda with receiver on [PrayerRequestBuilder][com.tauqeet.library.prayers.PrayerRequestBuilder]
 *                that configures the request.
 * @return [SafeResult.Success] on success, [SafeResult.Failure] on validation error.
 */
public fun getPrayerTimesSafe(builder: com.tauqeet.library.prayers.PrayerRequestBuilder.() -> Unit): SafeResult<PrayerTimesResult> = 
    Tauqeet().computePrayerTimesSafe(builder)
