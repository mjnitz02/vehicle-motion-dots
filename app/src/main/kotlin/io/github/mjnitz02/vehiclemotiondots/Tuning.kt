package io.github.mjnitz02.vehiclemotiondots

/** Every number that changes how the dots look or react. Edit, `task deploy`, look again. */
object Tuning {
    // ---- Motion filter ----

    /** Slower changes than this are treated as a steady push, and ignored. */
    const val LOW_CUT_HZ = 0.05f
    /** Faster changes than this are treated as vibration, and smoothed away. */
    const val HIGH_CUT_HZ = 1f

    /**
     * How fast, in radians per second, the device has to be tilting for the push to be halved.
     * Lower ignores more hand movement, and more of the ride with it.
     */
    const val TILT_DAMPING = 0.25f

    /** How long that takes to wear off, so the pause between two nudges isn't taken for a ride. */
    const val TILT_RELEASE_SECONDS = 1f

    // ---- Directions ----
    // 1 moves the dots against the motion, like scenery outside a window: the device is
    // pushed up and the dots go down, pushed right and they go left. -1 flips an axis.

    const val VERTICAL_SIGN = 1f
    const val HORIZONTAL_SIGN = 1f

    // ---- Response, in m/s² of filtered acceleration ----

    /** Multiplies each axis before anything below sees it. 0 turns an axis off. */
    const val VERTICAL_GAIN = 1f
    const val HORIZONTAL_GAIN = 1f

    /** Resting dots start moving above the first, and come to rest below the second. */
    const val START_ABOVE = 0.15f
    const val STOP_BELOW = 0.08f

    /** Strokes per second for each m/s², held between the two limits. */
    const val STROKE_RATE = 1.5f
    const val MIN_STROKE_RATE = 0.6f
    const val MAX_STROKE_RATE = 1.6f
    /** How fast the last stroke finishes once the motion has stopped. */
    const val SETTLE_STROKE_RATE = 1f

    // ---- Stroke shape ----

    /** How far a dot travels in one stroke. */
    const val VERTICAL_TRAVEL_DP = 44f
    const val HORIZONTAL_TRAVEL_DP = 22f

    /** The share of a stroke spent appearing, and the same again disappearing. */
    const val FADE = 0.2f
    /** Dot size at the very start and end of a stroke, as a share of full size. */
    const val FADED_SCALE = 0.3f

    // ---- Dots ----

    const val DOTS_PER_SIDE = 3
    /** Distance between dots, as a share of the screen height. */
    const val DOT_SPACING = 0.28f
    const val DOT_RADIUS_DP = 6f
    /** A dark dot with a light ring shows up on both light and dark content. */
    const val DOT_COLOR = 0xFF1A1A1A.toInt()
    const val RING_COLOR = 0xFFFFFFFF.toInt()
    const val RING_WIDTH_DP = 1.5f

    /** Width of the strip on each side. Dots rest in the middle of it, and it clips them. */
    const val STRIP_WIDTH_DP = 40f
}
