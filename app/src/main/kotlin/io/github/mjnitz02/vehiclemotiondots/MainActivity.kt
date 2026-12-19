package io.github.mjnitz02.vehiclemotiondots

import android.app.Activity
import android.app.StatusBarManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.drawable.Icon
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.TextView

/** Setup only: grant the overlay permission and add the tile. The tile does the rest. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.main)
        findViewById<Button>(R.id.allow_overlay).setOnClickListener { askForOverlay() }
        findViewById<Button>(R.id.add_tile).setOnClickListener { askToAddTile() }
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        findViewById<TextView>(R.id.version).text = getString(R.string.version, version)
    }

    override fun onResume() {
        super.onResume()
        val allowed = Settings.canDrawOverlays(this)
        findViewById<View>(R.id.allow_overlay).visibility = if (allowed) View.GONE else View.VISIBLE
        findViewById<View>(R.id.overlay_allowed).visibility =
            if (allowed) View.VISIBLE else View.GONE
    }

    private fun askForOverlay() {
        startActivity(
            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
        )
    }

    /** Android shows its own prompt, or does nothing if the tile is already there. */
    private fun askToAddTile() {
        getSystemService(StatusBarManager::class.java).requestAddTileService(
            ComponentName(this, DotsTileService::class.java),
            getString(R.string.tile_label),
            Icon.createWithResource(this, R.drawable.ic_dots),
            mainExecutor,
        ) {}
    }
}
