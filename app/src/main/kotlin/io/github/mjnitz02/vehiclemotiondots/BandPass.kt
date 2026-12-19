package io.github.mjnitz02.vehiclemotiondots

import kotlin.math.PI
import kotlin.math.exp

/** Smooths away changes faster than [cutoffHz]. Starts settled on the first sample. */
class LowPass(private val cutoffHz: Float) {
    private var value: Float? = null

    /** Takes the next sample, [seconds] after the one before it. */
    fun next(sample: Float, seconds: Float): Float {
        val last = value ?: sample
        val blend = 1f - exp(-2f * PI.toFloat() * cutoffHz * seconds)
        return (last + (sample - last) * blend).also { value = it }
    }
}

/** Keeps changes between two frequencies: removes steady pushes below and vibration above. */
class BandPass(lowCutHz: Float, highCutHz: Float) {
    private val smoothed = LowPass(highCutHz)
    private val baseline = LowPass(lowCutHz)

    fun next(sample: Float, seconds: Float): Float {
        val smooth = smoothed.next(sample, seconds)
        return smooth - baseline.next(smooth, seconds)
    }
}
