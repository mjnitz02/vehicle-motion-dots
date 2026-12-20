package io.github.mjnitz02.vehiclemotiondots

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.hardware.input.InputManager
import android.os.IBinder
import android.provider.Settings
import android.util.Log
import android.view.Choreographer
import android.view.Display
import android.view.Gravity
import android.view.WindowManager
import android.view.WindowManager.LayoutParams

/** The dots are on screen for exactly as long as this service is running. */
class OverlayService : Service(), SensorEventListener, Choreographer.FrameCallback {
    private val strokes = Strokes()
    private val motion = Motion()
    private val strips = mutableListOf<StripView>()

    private lateinit var display: Display
    private lateinit var windowManager: WindowManager

    private var gravity: Reading? = null
    private var lastSampleNanos = 0L
    private var lastFrameNanos = 0L
    private var animating = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        // Android kills an app that starts a foreground service and doesn't get this far, so
        // it comes before anything that can bail out.
        startForeground(NOTIFICATION_ID, notification())
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        isRunning = true
        display = getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
        addStrips()
        listen()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY

    override fun onDestroy() {
        isRunning = false
        getSystemService(SensorManager::class.java).unregisterListener(this)
        Choreographer.getInstance().removeFrameCallback(this)
        strips.forEach(windowManager::removeView)
        super.onDestroy()
    }

    // ---- Overlay ----

    private fun addStrips() {
        val context =
            createDisplayContext(display)
                .createWindowContext(LayoutParams.TYPE_APPLICATION_OVERLAY, null)
        windowManager = context.getSystemService(WindowManager::class.java)
        val width = (Tuning.STRIP_WIDTH_DP * context.resources.displayMetrics.density).toInt()
        for (side in listOf(Gravity.START, Gravity.END)) {
            val strip = StripView(context, strokes)
            windowManager.addView(strip, stripParams(width, side))
            strips += strip
        }
        Log.i(TAG, "Overlay on $display")
    }

    private fun stripParams(width: Int, side: Int) =
        LayoutParams(
                width,
                LayoutParams.MATCH_PARENT,
                LayoutParams.TYPE_APPLICATION_OVERLAY,
                LayoutParams.FLAG_NOT_FOCUSABLE or
                    LayoutParams.FLAG_NOT_TOUCHABLE or
                    LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT,
            )
            .apply {
                title = "Vehicle Motion Dots"
                gravity = side or Gravity.TOP
                // Use the whole screen, under the system bars and any camera cutout.
                fitInsetsTypes = 0
                layoutInDisplayCutoutMode = LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                // Any more opaque than this (0.8 by default) and Android blocks touches to
                // the app underneath.
                alpha = getSystemService(InputManager::class.java).maximumObscuringOpacityForTouch
            }

    // ---- Motion ----

    private fun listen() {
        val sensors = getSystemService(SensorManager::class.java)
        for (type in listOf(Sensor.TYPE_GRAVITY, Sensor.TYPE_LINEAR_ACCELERATION)) {
            val sensor = sensors.getDefaultSensor(type)
            Log.i(TAG, "Listening to $sensor")
            sensor?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y, z) = event.values
        val reading = Reading(x, y, z)
        // The two arrive separately at the same rate, so each push uses the latest gravity.
        if (event.sensor.type == Sensor.TYPE_GRAVITY) {
            gravity = reading
            return
        }
        val seconds = if (lastSampleNanos == 0L) 0f else (event.timestamp - lastSampleNanos) / 1e9f
        lastSampleNanos = event.timestamp
        val extra = extraMotion?.invoke(event.timestamp)
        motion.sample(
            reading,
            gravity ?: return,
            display.rotation,
            seconds,
            extraUp = extra?.first ?: 0f,
            extraRight = extra?.second ?: 0f,
        )
        if (!animating && strokes.wouldStart(motion.x, motion.y)) {
            animating = true
            lastFrameNanos = 0L
            Choreographer.getInstance().postFrameCallback(this)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    /** Runs once per screen refresh while the dots are moving, and not at all at rest. */
    override fun doFrame(frameNanos: Long) {
        val seconds = if (lastFrameNanos == 0L) 0f else (frameNanos - lastFrameNanos) / 1e9f
        lastFrameNanos = frameNanos
        strokes.advance(motion.x, motion.y, seconds)
        strips.forEach(StripView::invalidate)
        animating = !strokes.isResting
        if (animating) Choreographer.getInstance().postFrameCallback(this)
    }

    // ---- Notification ----

    // Android requires one for a foreground service. The app never asks for permission to show
    // notifications, so this shouldn't appear in the shade.
    private fun notification(): Notification {
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.app_name),
                    NotificationManager.IMPORTANCE_MIN,
                ),
            )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_dots)
            .setContentTitle(getString(R.string.notification_title))
            .build()
    }

    companion object {
        private const val TAG = "MotionDots"
        private const val CHANNEL_ID = "overlay"
        private const val NOTIFICATION_ID = 1

        var isRunning = false
            private set

        /**
         * Made-up motion to add to the sensor's, as (up, right) in m/s² at a sensor timestamp. Only
         * the debug build's FakeMotionReceiver sets this.
         */
        var extraMotion: ((Long) -> Pair<Float, Float>)? = null
    }
}
