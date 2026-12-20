package io.github.mjnitz02.vehiclemotiondots

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BandPassTest {
    private val filter = BandPass(lowCutHz = 0.05f, highCutHz = 1f)

    /** The largest output over the last 20 of 60 seconds, for a 1 m/s² wave on top of gravity. */
    private fun peakAt(hz: Float): Float {
        var peak = 0f
        for (i in 0 until 60 * RATE) {
            val seconds = i.toFloat() / RATE
            val out = filter.next(9.81f + sin(2f * PI.toFloat() * hz * seconds), 1f / RATE)
            if (seconds > 40f) peak = max(peak, abs(out))
        }
        return peak
    }

    @Test
    fun gravityAloneIsSilentFromTheFirstSample() {
        repeat(100) { assertEquals(0f, filter.next(9.81f, 1f / RATE), 1e-4f) }
    }

    @Test fun vehicleMotionGetsThrough() = assertTrue(peakAt(0.2f) > 0.9f)

    @Test fun vibrationIsSmoothedAway() = assertTrue(peakAt(15f) < 0.1f)

    @Test
    fun aSteadyLeanFadesOut() {
        filter.next(0f, 0f)
        var out = 0f
        repeat(20 * RATE) { out = filter.next(1f, 1f / RATE) }
        assertEquals(0f, out, 0.01f)
    }

    private companion object {
        const val RATE = 50
    }
}
