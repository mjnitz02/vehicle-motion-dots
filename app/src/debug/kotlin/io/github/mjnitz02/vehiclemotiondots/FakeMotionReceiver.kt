package io.github.mjnitz02.vehiclemotiondots

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlin.math.PI
import kotlin.math.sin

/**
 * Adds a made-up sway to the real sensor readings, so the dots can be checked at a desk. Debug
 * builds only, and only adb can send it. `task fake-motion` wraps the command.
 */
class FakeMotionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val up = intent.getFloatExtra("up", 0f)
        val right = intent.getFloatExtra("right", 0f)
        val hz = intent.getFloatExtra("hz", 0.2f)
        val seconds = intent.getFloatExtra("seconds", 20f)
        Log.i("MotionDots", "Fake motion: up=$up right=$right hz=$hz seconds=$seconds")

        var start = 0L
        OverlayService.extraMotion = { now ->
            if (start == 0L) start = now
            val elapsed = (now - start) / 1e9f
            if (elapsed > seconds) OverlayService.extraMotion = null
            val wave = if (elapsed > seconds) 0f else sin(2f * PI.toFloat() * hz * elapsed)
            Pair(up * wave, right * wave)
        }
    }
}
