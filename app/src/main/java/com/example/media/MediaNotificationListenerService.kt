package com.example.media

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Lightweight NotificationListenerService enabling real MediaSessionManager access
 * so MI-AT's Coolwalk media card reads live playback from Spotify, Audible, Mi RADIO, etc.
 */
class MediaNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        onSessionsChanged?.invoke()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        onSessionsChanged?.invoke()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        onSessionsChanged?.invoke()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        onSessionsChanged?.invoke()
    }

    companion object {
        @Volatile
        var onSessionsChanged: (() -> Unit)? = null
    }
}
