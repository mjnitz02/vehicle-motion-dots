package io.github.mjnitz02.vehiclemotiondots

import kotlin.math.hypot
import kotlin.math.min

/**
 * The one movement all the dots share: short strokes through their home position, each fading in,
 * gliding and fading out before the next begins. Because every stroke is bounded, the dots can't
 * drift away however long the motion lasts.
 *
 * x is right and y is down, as on screen.
 */
class Strokes {
    /** Progress through the stroke, 0 to 1. Dots are at home halfway through. */
    private var phase = HOME
    private var moving = false
    private var directionX = 0f
    private var directionY = 0f

    val isResting
        get() = !moving && phase == HOME

    /** Where the dots are, from -0.5 to 0.5 of a full stroke away from home. */
    val offsetX
        get() = directionX * (phase - HOME)

    val offsetY
        get() = directionY * (phase - HOME)

    /** 0 is invisible, 1 is fully there. */
    val visibility
        get() = min(1f, min(phase, 1f - phase) / Tuning.FADE)

    val scale
        get() = Tuning.FADED_SCALE + (1f - Tuning.FADED_SCALE) * visibility

    /** Whether this much motion would get resting dots going. */
    fun wouldStart(x: Float, y: Float) = hypot(x, y) > Tuning.START_ABOVE

    /** Moves on by [seconds], pushed by the filtered motion ([x], [y]). */
    fun advance(x: Float, y: Float, seconds: Float) {
        val strength = hypot(x, y)
        val wasResting = isResting
        moving = strength > if (moving) Tuning.STOP_BELOW else Tuning.START_ABOVE

        if (!moving) {
            if (!wasResting) settle(seconds)
            return
        }
        // At home the direction can change without the dots jumping.
        if (wasResting) aim(x, y, strength)
        val rate =
            (strength * Tuning.STROKE_RATE).coerceIn(
                Tuning.MIN_STROKE_RATE,
                Tuning.MAX_STROKE_RATE,
            )
        // When the motion reverses, so does the stroke, with no wait for it to finish.
        val along = if (x * directionX + y * directionY < 0f) -rate else rate
        phase += along * seconds
        if (phase <= 0f || phase >= 1f) {
            phase = 0f
            aim(x, y, strength)
        }
    }

    /** Finishes the stroke, then brings the dots back in as far as home. */
    private fun settle(seconds: Float) {
        val next = phase + Tuning.SETTLE_STROKE_RATE * seconds
        phase =
            when {
                phase <= HOME && next >= HOME -> HOME
                next >= 1f -> 0f
                else -> next
            }
    }

    private fun aim(x: Float, y: Float, strength: Float) {
        directionX = x / strength
        directionY = y / strength
    }

    private companion object {
        const val HOME = 0.5f
    }
}
