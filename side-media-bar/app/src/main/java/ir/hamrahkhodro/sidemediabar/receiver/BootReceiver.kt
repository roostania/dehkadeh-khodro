package ir.hamrahkhodro.sidemediabar.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings
import ir.hamrahkhodro.sidemediabar.model.DockPreferences
import ir.hamrahkhodro.sidemediabar.service.SideDockService

/**
 * Automatically restores the side dock when the car head unit or phone boots up.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action !in SUPPORTED_ACTIONS) return

        val prefs = DockPreferences(context)
        val settings = prefs.readSettings()
        if (settings.autoStartOnBoot && settings.enabled && Settings.canDrawOverlays(context)) {
            SideDockService.start(context)
        }
    }

    companion object {
        private val SUPPORTED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.QUICKBOOT_POWERON",
            "com.htc.intent.action.QUICKBOOT_POWERON"
        )
    }
}
