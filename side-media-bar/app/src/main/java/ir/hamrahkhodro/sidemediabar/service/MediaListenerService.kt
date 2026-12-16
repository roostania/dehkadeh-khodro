package ir.hamrahkhodro.sidemediabar.service

import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.service.notification.NotificationListenerService

/**
 * Optional notification listener enabling direct [android.media.session.MediaSessionManager]
 * access so the dock accurately reflects live play/pause state across media apps.
 */
class MediaListenerService : NotificationListenerService() {

    companion object {
        fun componentName(context: Context): ComponentName =
            ComponentName(context.applicationContext, MediaListenerService::class.java)

        fun isEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val target = componentName(context).flattenToString()
            return flat.split(':').any { it.equals(target, ignoreCase = true) }
        }
    }
}
