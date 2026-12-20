// TODO(0.5.0): Remove this shim by migrating the remaining tests to the
// top-level calculatePrayerTimes / qiblaDirection API. Currently used by:
// CIParityTest, ExactParityTest, ParityExportTest, ComparisonDumper,
// RobustnessAndSafetyTest, RealWorldCitiesTest, HighLatitudeTest,
// HighLatitudeRuleTest, SolsticeTest, SolsticeAndHighLatitudeTest.
package com.tauqeet.library

import com.tauqeet.library.prayers.CalculationMethod
import com.tauqeet.library.prayers.CalculationMethodParameters
import com.tauqeet.library.prayers.HighLatitudeRule
import com.tauqeet.library.prayers.Madhab
import com.tauqeet.library.prayers.PrayerRequest
import com.tauqeet.library.prayers.PrayerStatus
import com.tauqeet.library.prayers.PrayerTimesMetadata
import com.tauqeet.library.prayers.PrayerTimesResult
import com.tauqeet.library.prayers.RoundingStrategy
import com.tauqeet.library.prayers.computePrayerTimes as internalComputePrayerTimes
import com.tauqeet.library.time.dateToJulianDay

internal class Tauqeet(
    val method: CalculationMethod = CalculationMethod.KARACHI,
    val madhab: Madhab = Madhab.HANAFI,
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT,
    val elevationMeters: Double = 0.0,
    val temperatureC: Double = 10.0,
    val pressureMbar: Double = 1010.0,
    val customMethodParams: CalculationMethodParameters? = null,
    val roundingStrategy: RoundingStrategy = RoundingStrategy.FIQH_IHTIYAT
) {
    fun computePrayerTimes(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lng: Double,
        timezoneOffset: Double = 0.0,
        includeAdvancedMetadata: Boolean = false
    ): PrayerTimesData {
        val m = month.toString().padStart(2, '0')
        val d = day.toString().padStart(2, '0')
        val y = year.toString().padStart(4, '0')
        val res = calculatePrayerTimes(
            PrayerTimesOptions(
                lat = lat,
                lng = lng,
                date = "$y-$m-$d",
                method = method.name,
                madhab = madhab.name,
                highLatitudeRule = highLatitudeRule.name,
                timezoneOffset = timezoneOffset,
                elevationMeters = elevationMeters,
                temperatureC = temperatureC,
                pressureMbar = pressureMbar,
                roundingStrategy = roundingStrategy.name
            )
        )
        if (!res.ok || res.value == null) {
            throw TauqeetException(TauqeetErrorCode.INVALID_LATITUDE, res.error?.message ?: "Error")
        }
        return res.value
    }

    fun computePrayerTimes(request: PrayerRequest): PrayerTimesResult {
        val jd = dateToJulianDay(request.date.year, request.date.month, request.date.day.toDouble())
        val paramsToUse = request.calculationParameters.customMethodParams ?: request.calculationParameters.method.params
        val methodName = if (request.calculationParameters.customMethodParams != null) "CUSTOM" else request.calculationParameters.method.name
        val raw = internalComputePrayerTimes(
            lat = request.latitude,
            lng = request.longitude,
            jd = jd,
            methodParams = paramsToUse,
            methodName = methodName,
            madhab = request.calculationParameters.madhab,
            highLatRule = request.calculationParameters.highLatitudeRule,
            elevationMeters = request.calculationParameters.elevationMeters,
            temperatureC = request.calculationParameters.temperatureC,
            pressureMbar = request.calculationParameters.pressureMbar,
            includeAdvancedMetadata = request.includeAdvancedMetadata,
            roundingStrategy = request.calculationParameters.roundingStrategy
        )
        val offsetMs = (request.timeZoneOffset * 3_600_000.0).toLong()
        fun shift(ms: Long?): Long? = ms?.let { it + offsetMs }
        return raw.copy(
            fajr = shift(raw.fajr),
            sunrise = shift(raw.sunrise),
            dhahwaKubra = shift(raw.dhahwaKubra),
            dhuhr = shift(raw.dhuhr),
            asr = shift(raw.asr),
            maghrib = shift(raw.maghrib),
            isha = shift(raw.isha)
        )
    }

    fun qiblaBearing(lat: Double, lng: Double): Double? {
        val res = qiblaDirection(QiblaOptions(lat, lng))
        if (!res.ok || res.value == null) {
            throw TauqeetException(TauqeetErrorCode.INVALID_LATITUDE, res.error?.message ?: "Error")
        }
        return res.value.bearing
    }
}
