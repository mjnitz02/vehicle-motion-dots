package io.github.mjnitz02.vehiclemotiondots

import android.annotation.SuppressLint
import android.content.Intent
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

/** The Quick Settings tile: the app's on/off switch. */
class DotsTileService : TileService() {
    override fun onStartListening() = show(OverlayService.isRunning)

    // The replacement lint asks for only exists from Android 14, and this targets 13.
    @SuppressLint("StartActivityAndCollapseDeprecated")
    override fun onClick() {
        if (!Settings.canDrawOverlays(this)) {
            startActivityAndCollapse(
                Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
            return
        }
        val turnOn = !OverlayService.isRunning
        val service = Intent(this, OverlayService::class.java)
        if (turnOn) startForegroundService(service) else stopService(service)
        show(turnOn)
    }

    private fun show(on: Boolean) {
        val tile = qsTile ?: return
        tile.state = if (on) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.updateTile()
    }
}
