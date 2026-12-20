package io.github.mjnitz02.vehiclemotiondots

import android.content.Intent
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/**
 * Debug builds only: a tile that starts and stops a [Recording], so a ride can be captured without
 * a computer.
 *
 * The dots have to stay on while it runs. Android gives no sensor data to an app in the background
 * without a foreground service, so starting a recording turns them on.
 */
class RecordTileService : TileService() {
    override fun onStartListening() = show()

    override fun onClick() {
        val running = recording
        if (running != null) {
            running.stop()
            recording = null
        } else {
            startForegroundService(Intent(this, OverlayService::class.java))
            recording = Recording(applicationContext)
        }
        show()
    }

    private fun show() {
        val tile = qsTile ?: return
        tile.state = if (recording != null) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }

    private companion object {
        var recording: Recording? = null
    }
}
