package io.github.mjnitz02.vehiclemotiondots

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.HandlerThread
import android.util.Log
import android.view.Display
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Writes the raw motion sensors to a CSV from when it's created until [stop], for tuning. About 1.5
 * MB a minute. `task recordings` fetches the files.
 */
class Recording(context: Context) : SensorEventListener {
    private val sensors = context.getSystemService(SensorManager::class.java)
    private val display =
        context.getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
    private val thread = HandlerThread("recording").apply { start() }
    private val handler = Handler(thread.looper)
    private val file =
        File(
            File(context.getExternalFilesDir(null), "recordings").apply { mkdirs() },
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmmss")) + ".csv",
        )
    private val out = file.bufferedWriter()
    private var rows = 0

    init {
        out.write("nanos,sensor,x,y,z,rotation\n")
        for (type in SENSORS.keys) {
            sensors.getDefaultSensor(type)?.let {
                sensors.registerListener(this, it, INTERVAL_MICROS, handler)
            }
        }
        Log.i(TAG, "Recording to $file")
    }

    fun stop() {
        sensors.unregisterListener(this)
        // Behind any readings still waiting to be written.
        handler.post {
            out.close()
            thread.quitSafely()
            Log.i(TAG, "Recording finished: $rows rows in $file")
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val (x, y, z) = event.values
        val name = SENSORS[event.sensor.type]
        out.write("${event.timestamp},$name,$x,$y,$z,${display.rotation}\n")
        // Every few seconds, so being killed mid-ride loses almost nothing.
        if (++rows % FLUSH_ROWS == 0) out.flush()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    private companion object {
        const val TAG = "MotionDots"
        const val INTERVAL_MICROS = 10_000
        const val FLUSH_ROWS = 1_000

        val SENSORS =
            mapOf(
                Sensor.TYPE_ACCELEROMETER to "accel",
                Sensor.TYPE_GYROSCOPE to "gyro",
                Sensor.TYPE_GRAVITY to "gravity",
                Sensor.TYPE_LINEAR_ACCELERATION to "linear",
            )
    }
}
