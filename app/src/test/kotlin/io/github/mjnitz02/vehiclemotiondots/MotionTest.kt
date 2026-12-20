package io.github.mjnitz02.vehiclemotiondots

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {
    private val motion = Motion()
    private val still = Reading(0f, 0f, 0f)
    private val upright = Reading(0f, 9.81f, 0f)
    private val flat = Reading(0f, 0f, 9.81f)

    /** One second at rest, then a fifth of a second of [push]. */
    private fun push(push: Reading, gravity: Reading, quarterTurns: Int = 0) {
        repeat(50) { motion.sample(still, gravity, quarterTurns, STEP) }
        repeat(10) { motion.sample(push, gravity, quarterTurns, STEP) }
    }

    @Test
    fun pushedUpWhileUprightMovesDotsDown() {
        push(Reading(0f, 1f, 0f), upright)
        assertTrue(motion.y * Tuning.VERTICAL_SIGN > 0.1f)
        assertEquals(0f, motion.x, 1e-4f)
    }

    @Test
    fun pushedUpWhileLyingFlatMovesDotsDownToo() {
        push(Reading(0f, 0f, 1f), flat)
        assertTrue(motion.y * Tuning.VERTICAL_SIGN > 0.1f)
    }

    @Test
    fun pushedRightMovesDotsLeft() {
        push(Reading(1f, 0f, 0f), upright)
        assertTrue(motion.x * Tuning.HORIZONTAL_SIGN < -0.1f)
    }

    /** The Thor's landscape. Checked on the device: rocking it left first reads as left. */
    @Test
    fun pushedRightInLandscapeMovesDotsLeft() {
        push(Reading(0f, -1f, 0f), flat, quarterTurns = 1)
        assertTrue(motion.x * Tuning.HORIZONTAL_SIGN < -0.1f)
    }

    @Test
    fun pushedForwardIsIgnored() {
        push(Reading(0f, 0f, 1f), upright)
        assertEquals(0f, motion.x, 1e-4f)
        assertEquals(0f, motion.y, 1e-4f)
    }

    @Test
    fun tiltingWhilePushedHoldsTheDotsBack() {
        push(Reading(0f, -1f, 0f), flat, quarterTurns = 1)
        val steady = abs(motion.x)
        var angle = 0f
        repeat(50) { motion.sample(still, flat, 1, STEP) }
        repeat(60) {
            angle += 1.5f * STEP
            val gravity = Reading(9.81f * sin(angle), 0f, 9.81f * cos(angle))
            motion.sample(Reading(0f, if (it < 50) 0f else -1f, 0f), gravity, 1, STEP)
        }
        assertTrue(abs(motion.x) < steady / 5)
    }

    private companion object {
        const val STEP = 0.02f
    }
}
