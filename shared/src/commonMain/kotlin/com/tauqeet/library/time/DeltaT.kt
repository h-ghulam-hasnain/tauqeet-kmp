package com.tauqeet.library.time

import com.tauqeet.library.TauqeetErrorCode
import com.tauqeet.library.TauqeetException
import kotlin.math.floor
import kotlin.math.pow

@Throws(TauqeetException::class)
internal fun calculateDeltaT(year: Double): Double {
    if (year < -2000.0 || year > 3000.0) {
        throw TauqeetException(TauqeetErrorCode.INVALID_DATE, "Year out of range. Astronomical models are only valid between years -2000 and 3000.")
    }
    if (year < -500.0) {
        val u = (year - 1820.0) / 100.0
        return -20.0 + 32.0 * u * u
    }
    if (year < 500.0) {
        val u = year / 100.0
        return (
            10583.6 -
            1014.41 * u +
            33.7831 * u * u -
            5.95205 * u * u * u -
            0.179848 * u.pow(4.0) +
            0.0221741 * u.pow(5.0) +
            0.00903165 * u.pow(6.0)
        )
    }
    if (year < 1600.0) {
        val u = (year - 1000.0) / 100.0
        return (
            1570.0 -
            157.42 * u -
            51.5205 * u * u +
            17.5101 * u * u * u -
            0.720364 * u.pow(4.0) +
            0.01633 * u.pow(5.0) -
            0.113063 * u.pow(6.0)
        )
    }
    if (year < 1700.0) {
        val t = year - 1600.0
        return 120.0 - 0.9808 * t - 0.01532 * t * t + (t * t * t) / 7129.0
    }
    if (year < 1800.0) {
        val t = year - 1700.0
        return (
            8.83 + 0.1603 * t - 0.0059285 * t * t + 0.00013336 * t * t * t - t.pow(4.0) / 1174000.0
        )
    }
    if (year < 1860.0) {
        val t = year - 1800.0
        return (
            13.72 -
            0.332447 * t +
            0.0068612 * t * t +
            0.0041116 * t * t * t -
            t.pow(4.0) / 1022000.0 +
            t.pow(5.0) / 26160000.0 -
            t.pow(6.0) / 200000000.0
        )
    }
    if (year < 1900.0) {
        val t = year - 1860.0
        return (
            7.62 +
            0.5737 * t -
            0.251754 * t * t +
            0.0168066 * t * t * t -
            t.pow(4.0) / 328000.0 +
            t.pow(5.0) / 21200000.0
        )
    }
    if (year < 2033.0) {
        val TABLE = doubleArrayOf(
            -2.79, -1.35, 0.01, 1.30, 2.57, 3.83, 5.10, 6.39, 7.70, 9.03,
            10.39, 11.76, 13.14, 14.50, 15.82, 17.09, 18.25, 19.29, 20.16, 20.81,
            21.20, 21.97, 22.60, 23.11, 23.50, 23.78, 23.98, 24.10, 24.16, 24.17,
            24.13, 24.07, 24.00, 23.92, 23.86, 23.82, 23.81, 23.86, 23.96, 24.14,
            24.41, 24.77, 25.34, 25.88, 26.39, 26.88, 27.35, 27.80, 28.24, 28.66,
            29.07, 29.47, 29.87, 30.26, 30.65, 31.05, 31.44, 31.84, 32.25, 32.67,
            33.10, 33.58, 33.99, 34.50, 35.10, 35.79, 36.55, 37.38, 38.27, 39.21,
            40.19, 41.21, 42.23, 43.37, 44.48, 45.48, 46.46, 47.52, 48.53, 49.59,
            50.54, 51.38, 52.17, 52.96, 53.79, 54.34, 54.87, 55.32, 55.82, 56.30,
            56.86, 57.57, 58.31, 59.12, 59.98, 60.79, 61.63, 62.29, 62.97, 63.47,
            63.83, 64.09, 64.30, 64.47, 64.57, 64.69, 64.85, 65.15, 65.46, 65.78,
            66.07, 66.32, 66.60, 66.91, 67.28, 67.64, 68.10, 68.59, 68.97, 69.22,
            69.36, 69.36, 69.29, 69.20, 69.18, 69.87, 70.50, 71.10, 71.70, 72.30,
            72.90, 73.40, 74.00
        )

        val idx = floor(year - 1900.0).toInt()
        val frac = year - floor(year)
        val dT0 = TABLE[idx]
        if (idx + 1 < TABLE.size) {
            val dT1 = TABLE[idx + 1]
            return dT0 + frac * (dT1 - dT0)
        }
        return dT0
    }
    if (year < 2050.0) {
        val t = year - 2000.0
        return 62.92 + 0.32217 * t + 0.005589 * t * t
    }
    if (year < 2150.0) {
        return -20.0 + 32.0 * ((year - 1820.0) / 100.0).pow(2.0) - 0.5628 * (2150.0 - year)
    }
    val u = (year - 1820.0) / 100.0
    return -20.0 + 32.0 * u * u
}
