package io.github.mjnitz02.vehiclemotiondots

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView

/** Placeholder screen: shows which version is installed. */
class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val version = packageManager.getPackageInfo(packageName, 0).versionName
        setContentView(
            TextView(this).apply {
                gravity = Gravity.CENTER
                text = getString(R.string.version, version)
            },
        )
    }
}
