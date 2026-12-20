package com.tauqeet.library

import com.tauqeet.library.qibla.tauqeetQibla
import kotlin.js.ExperimentalJsExport
import kotlin.js.JsExport

/**
 * Options for [qiblaDirection].
 *
 * @property lat Observer latitude in decimal degrees (−90.0 to 90.0).
 * @property lng Observer longitude in decimal degrees (−180.0 to 180.0).
 */
public data class QiblaOptions(
    public val lat: Double,
    public val lng: Double
)

/**
 * Qibla bearing (degrees clockwise from True North) and distance to the Kaaba in kilometers.
 */
@OptIn(ExperimentalJsExport::class)
@JsExport
public data class QiblaData(
    public val bearing: Double?,
    public val distanceKm: Double
)

/**
 * Calculates the Qibla bearing and distance to the Kaaba for the given [options].
 *
 * Never throws; validation errors are returned in [TauqeetResult.error].
 */
public fun qiblaDirection(options: QiblaOptions): TauqeetResult<QiblaData> {
    return try {
        validateLatitude(options.lat)
        validateLongitude(options.lng)
        val result = tauqeetQibla(options.lat, options.lng)
        if (result == null) {
            TauqeetResult(ok = true, value = QiblaData(bearing = null, distanceKm = 0.0))
        } else {
            TauqeetResult(ok = true, value = QiblaData(bearing = result.bearing, distanceKm = result.distanceKm))
        }
    } catch (e: TauqeetException) {
        TauqeetResult(
            ok = false,
            error = TauqeetErrorInfo(e.errorCode.name, e.message ?: "Validation error")
        )
    } catch (e: Throwable) {
        TauqeetResult(
            ok = false,
            error = TauqeetErrorInfo("UNKNOWN_ERROR", e.message ?: "Unknown error")
        )
    }
}
