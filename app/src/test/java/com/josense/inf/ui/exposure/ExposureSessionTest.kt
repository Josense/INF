package com.josense.inf.ui.exposure

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ExposureSessionTest {
    @Test
    fun reportsAtThresholdOnlyOnceEvenAfterScrollingAway() {
        val session = ExposureSession<Int>(0.5f)
        assertNull(session.record(1, 49, 100))
        assertEquals(0.5f, session.record(1, 50, 100))
        assertNull(session.record(1, 100, 100))
        assertNull(session.record(1, 0, 100))
        assertNull(session.record(1, 85, 100))
    }

    @Test
    fun deduplicatesByKeyUntilListIsHidden() {
        val session = ExposureSession<String>(0.75f)
        assertNull(session.record("A", 60, 100))
        assertEquals(0.8f, session.record("A", 80, 100))
        assertEquals(1f, session.record("B", 100, 100))
        assertNull(session.record("A", 100, 100))
        session.reset()
        assertEquals(1f, session.record("A", 100, 100))
    }

    @Test
    fun zeroThresholdStillRequiresVisiblePixels() {
        val session = ExposureSession<Int>(0f)
        assertNull(session.record(1, 0, 0))
        assertNull(session.record(1, 0, 100))
        assertEquals(0.01f, session.record(1, 1, 100))
    }

    @Test
    fun fullVisibilityRequiresWholeCard() {
        val session = ExposureSession<Int>(1f)
        assertNull(session.record(1, 99, 100))
        assertEquals(1f, session.record(1, 100, 100))
    }

    @Test
    fun rejectsInvalidThresholds() {
        for (threshold in listOf(-0.1f, 1.1f, Float.NaN)) {
            assertThrows(IllegalArgumentException::class.java) { ExposureSession<Int>(threshold) }
        }
    }
}
