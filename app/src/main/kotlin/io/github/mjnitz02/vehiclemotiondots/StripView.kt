package io.github.mjnitz02.vehiclemotiondots

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

/** One side's column of dots. Both sides draw the same [strokes], so they always match. */
@SuppressLint("ViewConstructor") // Only ever created in code.
class StripView(context: Context, private val strokes: Strokes) : View(context) {
    private val density = resources.displayMetrics.density
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Tuning.DOT_COLOR }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Tuning.RING_COLOR }

    override fun onDraw(canvas: Canvas) {
        val alpha = (strokes.visibility * 255).toInt()
        dot.alpha = alpha
        ring.alpha = alpha
        val radius = Tuning.DOT_RADIUS_DP * density * strokes.scale
        val ringRadius = radius + Tuning.RING_WIDTH_DP * density * strokes.scale

        val x = width / 2f + strokes.offsetX * Tuning.HORIZONTAL_TRAVEL_DP * density
        val middle = height / 2f + strokes.offsetY * Tuning.VERTICAL_TRAVEL_DP * density
        for (i in 0 until Tuning.DOTS_PER_SIDE) {
            val fromMiddle = i - (Tuning.DOTS_PER_SIDE - 1) / 2f
            val y = middle + fromMiddle * Tuning.DOT_SPACING * height
            canvas.drawCircle(x, y, ringRadius, ring)
            canvas.drawCircle(x, y, radius, dot)
        }
    }
}
