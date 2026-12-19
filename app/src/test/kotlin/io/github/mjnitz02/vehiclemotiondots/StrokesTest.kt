package io.github.mjnitz02.vehiclemotiondots

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokesTest {
    private val strokes = Strokes()
    private val push = Tuning.START_ABOVE * 3

    @Test
    fun restsAtHomeFullyVisible() {
        strokes.advance(0f, Tuning.START_ABOVE / 2, FRAME)
        assertTrue(strokes.isResting)
        assertEquals(0f, strokes.offsetY, 0f)
        assertEquals(1f, strokes.visibility, 0f)
    }

    @Test
    fun movesTheWayItIsPushed() {
        repeat(5) { strokes.advance(0f, push, FRAME) }
        assertTrue(strokes.offsetY > 0f)
        assertEquals(0f, strokes.offsetX, 0f)
    }

    @Test
    fun neverLeavesItsBandAndIsInvisibleWhenItJumpsBack() {
        var last = strokes.offsetY
        var jumps = 0
        repeat(60 * 60) {
            strokes.advance(0f, push, FRAME)
            assertTrue(abs(strokes.offsetY) <= 0.5f)
            if (abs(strokes.offsetY - last) > 0.1f) {
                jumps++
                assertEquals(0f, strokes.visibility, 0f)
            }
            last = strokes.offsetY
        }
        assertTrue(jumps > 10)
    }

    @Test
    fun reversesAtOnce() {
        repeat(5) { strokes.advance(0f, push, FRAME) }
        val before = strokes.offsetY
        strokes.advance(0f, -push, FRAME)
        assertTrue(strokes.offsetY < before)
    }

    @Test
    fun comesBackToRestWhenTheMotionStops() {
        repeat(20) { strokes.advance(push, 0f, FRAME) }
        assertFalse(strokes.isResting)
        repeat(3 * 60) { strokes.advance(0f, 0f, FRAME) }
        assertTrue(strokes.isResting)
        assertEquals(0f, strokes.offsetX, 0f)
    }

    private companion object {
        const val FRAME = 1f / 60
    }
}
