package com.tauqeet.library

import com.tauqeet.library.prayers.CalculationMethod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.await
import kotlinx.coroutines.test.runTest

class TauqeetExportTest {
    @Test
    fun qiblaBearingReturnsSuccessForValidCoordinates() {
        val result = qiblaBearing(51.5072, -0.1276)
        assertEquals("SUCCESS", result.status)
        assertNotNull(result.bearing)
        assertNull(result.errorMessage)
    }

    @Test
    fun qiblaBearingReturnsErrorForInvalidLatitude() {
        val result = qiblaBearing(95.0, 0.0)
        assertEquals("ERROR", result.status)
        assertNull(result.bearing)
        assertTrue(result.errorMessage?.contains("latitude", ignoreCase = true) == true)
    }

    @Test
    fun calculatePrayerTimesParsesIsoDateAndHonorsMethod() = runTest {
        val mwl = calculatePrayerTimes(
            latitude = 24.4539,
            longitude = 54.3773,
            isoDate = "2026-01-15",
            method = CalculationMethod.MWL.ordinal
        ).await()

        assertEquals("SUCCESS", mwl.status)
        assertEquals("MWL", mwl.method)
        assertNotNull(mwl.fajr)
    }

    @Test
    fun calculatePrayerTimesReturnsErrorOnInvalidDateOrMethod() = runTest {
        val badDate = calculatePrayerTimes(24.4539, 54.3773, "not-a-date", 5).await()
        assertEquals("ERROR", badDate.status)
        assertNotNull(badDate.errorMessage)

        val badMethod = calculatePrayerTimes(24.4539, 54.3773, "2026-01-15", 999).await()
        assertEquals("ERROR", badMethod.status)
        assertNotNull(badMethod.errorMessage)
    }
}
