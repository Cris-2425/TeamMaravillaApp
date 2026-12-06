package com.example.teammaravillaapp.component

/** Detecta parejas de pulsaciones sin retrasar la primera ni conservar gestos entre sesiones. */
internal class HomeTapTracker {
    private var previous: Long? = null

    fun isDoubleTap(now: Long): Boolean {
        val doubleTap = previous?.let { now - it in 0..350 } == true
        previous = if (doubleTap) null else now
        return doubleTap
    }

    fun reset() { previous = null }
}
