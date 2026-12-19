package com.tauqeet.library.astronomy

/**
 * Computes the effect of solar aberration on the apparent position of the Sun.
 */
internal fun computeSolarAberration(distanceAu: Double): Double {
    return -SUN_ABERRATION_SECONDS / distanceAu / 3600.0
}
