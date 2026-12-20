package com.tauqeet.library

import com.tauqeet.library.js.JsPrayerTimesOptions
import com.tauqeet.library.js.JsQiblaOptions
import com.tauqeet.library.js.calculatePrayerTimesJs
import com.tauqeet.library.js.qiblaDirectionJs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TauqeetExportTest {

    @Test
    fun testCalculatePrayerTimesDefaults() {
        val res = calculatePrayerTimesJs(
            JsPrayerTimesOptions(lat = 24.86, lng = 67.0, date = "2026-01-15")
        )
        assertTrue(res.ok)
        assertNull(res.error)
        val data = res.value
        assertNotNull(data)
        assertNotNull(data.fajr)
        assertNotNull(data.dhuhr)
        assertNotNull(data.maghrib)
        assertEquals("KARACHI", data.method)
        assertEquals("HANAFI", data.madhab)
    }

    @Test
    fun testCalculatePrayerTimesWithMethod() {
        val res = calculatePrayerTimesJs(
            JsPrayerTimesOptions(lat = 24.86, lng = 67.0, date = "2026-01-15", method = "MWL")
        )
        assertTrue(res.ok)
        assertEquals("MWL", res.value?.method)
    }

    @Test
    fun testCalculatePrayerTimesInvalidDateReturnsError() {
        val res = calculatePrayerTimesJs(
            JsPrayerTimesOptions(lat = 24.86, lng = 67.0, date = "not-a-date")
        )
        assertFalse(res.ok)
        assertNull(res.value)
        assertNotNull(res.error)
        assertEquals("INVALID_DATE", res.error?.code)
    }

    @Test
    fun testQiblaDirection() {
        val res = qiblaDirectionJs(JsQiblaOptions(lat = 24.86, lng = 67.0))
        assertTrue(res.ok)
        assertNull(res.error)
        val data = res.value
        assertNotNull(data)
        assertNotNull(data.bearing)
        assertTrue(data.distanceKm > 0.0)
    }
}
