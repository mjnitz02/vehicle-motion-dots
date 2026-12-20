package io.github.mjnitz02.vehiclemotiondots

import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sqrt

/** A reading in the sensor's own axes. */
data class Reading(val x: Float, val y: Float, val z: Float) {
    fun dot(other: Reading) = x * other.x + y * other.y + z * other.z

    operator fun minus(other: Reading) = Reading(x - other.x, y - other.y, z - other.z)

    operator fun div(by: Float) = Reading(x / by, y / by, z / by)

    val length
        get() = sqrt(dot(this))
}

/**
 * Turns sensor readings into how hard, and which way, to push the dots. Forward/back is ignored.
 *
 * Android uses the gyro to split the accelerometer into gravity and everything else. Without that
 * split, tilting the device by hand looks like a sideways push ten times stronger than a real one.
 */
class Motion {
    private val verticalFilter = BandPass(Tuning.LOW_CUT_HZ, Tuning.HIGH_CUT_HZ)
    private val horizontalFilter = BandPass(Tuning.LOW_CUT_HZ, Tuning.HIGH_CUT_HZ)
    private val tiltFilter = LowPass(Tuning.HIGH_CUT_HZ)
    private var lastUp: Reading? = null
    private var tiltSpeed = 0f

    /** The push on the dots in m/s²: x is right and y is down, as on screen. */
    var x = 0f
        private set

    var y = 0f
        private set

    /**
     * Takes a pair of readings. [gravity] points up, the way Android reports it. [quarterTurns] is
     * the display's rotation (`Surface.ROTATION_*`), which says which sensor axis runs across the
     * screen.
     *
     * [extraUp] and [extraRight] are made-up motion to add on top, for testing at a desk.
     */
    fun sample(
        acceleration: Reading,
        gravity: Reading,
        quarterTurns: Int,
        seconds: Float,
        extraUp: Float = 0f,
        extraRight: Float = 0f,
    ) {
        if (gravity.length == 0f) return
        val up = gravity / gravity.length
        val right =
            when (quarterTurns) {
                0 -> acceleration.x
                1 -> -acceleration.y
                2 -> -acceleration.x
                else -> acceleration.y
            }
        val vertical = verticalFilter.next(acceleration.dot(up) + extraUp, seconds)
        val horizontal = horizontalFilter.next(right + extraRight, seconds)

        // Up is negative on screen, and the dots go against the motion, so up needs no flip.
        val damping = tiltDamping(up, seconds)
        y = vertical * damping * Tuning.VERTICAL_GAIN * Tuning.VERTICAL_SIGN
        x = -horizontal * damping * Tuning.HORIZONTAL_GAIN * Tuning.HORIZONTAL_SIGN
    }

    /**
     * 1 when held steady, falling towards 0 the faster the device is tilted: that's a hand, not a
     * vehicle. Turning while level doesn't count, because vehicles do that.
     */
    private fun tiltDamping(up: Reading, seconds: Float): Float {
        val last = lastUp
        lastUp = up
        if (last == null || seconds <= 0f) return 1f
        val now = tiltFilter.next((up - last).length / seconds, seconds)
        tiltSpeed = max(now, tiltSpeed * exp(-seconds / Tuning.TILT_RELEASE_SECONDS))
        val ratio = tiltSpeed / Tuning.TILT_DAMPING
        return 1f / (1f + ratio * ratio)
    }
}
