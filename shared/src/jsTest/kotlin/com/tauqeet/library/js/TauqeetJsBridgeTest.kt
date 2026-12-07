package com.tauqeet.library.js

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class TauqeetJsBridgeTest {
    @Test
    fun environmentalInputsAffectPrayerTimes() {
        val seaLevel = TauqeetJsBridge.calculatePrayerTimes(
            lat = 24.4539,
            lng = 54.3773,
            year = 2026,
            month = 12,
            day = 7
        )
        val elevated = TauqeetJsBridge.calculatePrayerTimes(
            lat = 24.4539,
            lng = 54.3773,
            year = 2026,
            month = 12,
            day = 7,
            elevationMeters = 2000.0,
            temperatureC = 20.0,
            pressureMbar = 800.0
        )

        assertEquals("SUCCESS", elevated.status)
        assertNotEquals(seaLevel.sunrise, elevated.sunrise)
    }

    @Test
    fun outOfRangeEnvironmentalInputReturnsError() {
        val result = TauqeetJsBridge.calculatePrayerTimes(
            lat = 24.4539,
            lng = 54.3773,
            year = 2026,
            month = 12,
            day = 7,
            pressureMbar = 1101.0
        )

        assertEquals("ERROR", result.status)
        assertEquals(true, result.errorMessage?.contains("pressureMbar"))
    }
}
