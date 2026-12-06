package com.example.teammaravillaapp.component

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeTapTrackerTest {
    @Test fun firstTapIsImmediateAndSecondWithinWindowReturnsToRoot() {
        val taps = HomeTapTracker()
        assertFalse(taps.isDoubleTap(1000))
        assertTrue(taps.isDoubleTap(1350))
        assertFalse(taps.isDoubleTap(1400))
    }

    @Test fun slowTapsDoNotReturnToRoot() {
        val taps = HomeTapTracker()
        assertFalse(taps.isDoubleTap(1000))
        assertFalse(taps.isDoubleTap(1351))
        assertTrue(taps.isDoubleTap(1600))
    }

    @Test fun anotherTabBreaksThePair() {
        val taps = HomeTapTracker()
        assertFalse(taps.isDoubleTap(1000))
        taps.reset()
        assertFalse(taps.isDoubleTap(1100))
    }
}
