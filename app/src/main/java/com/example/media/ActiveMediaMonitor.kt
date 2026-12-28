package com.example.media

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.app.NotificationManagerCompat
import com.example.model.ActiveMediaState

/**
 * Monitors active Android MediaSessions via MediaSessionManager + NotificationListenerService.
 * Falls back cleanly when notification listener permission has not been granted yet.
 */
class ActiveMediaMonitor(
    context: Context,
    private val onMediaStateChanged: (ActiveMediaState) -> Unit,
) {
    private val appContext = context.applicationContext
    private val mediaSessionManager =
        appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
    private val listenerComponent =
        ComponentName(appContext, MediaNotificationListenerService::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var isStarted = false
    private var activeController: MediaController? = null
    private var preferredPackage: String = ""

    fun setPreferredPackage(packageName: String) {
        if (preferredPackage == packageName) return
        preferredPackage = packageName
        if (isStarted) {
            refresh()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            mainHandler.post { bindBestController(controllers.orEmpty()) }
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            emitCurrentControllerState()
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            emitCurrentControllerState()
        }

        override fun onSessionDestroyed() {
            refresh()
        }
    }

    fun isPermissionGranted(): Boolean {
        return runCatching {
            NotificationManagerCompat.getEnabledListenerPackages(appContext)
                .contains(appContext.packageName)
        }.getOrDefault(false)
    }

    fun start() {
        if (isStarted) {
            refresh()
            return
        }
        isStarted = true
        MediaNotificationListenerService.onSessionsChanged = {
            mainHandler.post { refresh() }
        }
        tryRegisterSessionsListener()
        refresh()
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        MediaNotificationListenerService.onSessionsChanged = null
        runCatching {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        }
        detachController()
    }

    fun refresh() {
        if (!isPermissionGranted()) {
            detachController()
            onMediaStateChanged(ActiveMediaState())
            return
        }
        tryRegisterSessionsListener()
        val controllers = runCatching {
            mediaSessionManager?.getActiveSessions(listenerComponent).orEmpty()
        }.getOrDefault(emptyList())
        bindBestController(controllers)
    }

    fun togglePlayPause(): Boolean {
        val controller = activeController ?: return false
        val state = controller.playbackState?.state
        return runCatching {
            if (state == PlaybackState.STATE_PLAYING || state == PlaybackState.STATE_BUFFERING) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
            true
        }.getOrDefault(false)
    }

    fun skipNext(): Boolean {
        val controller = activeController ?: return false
        return runCatching {
            controller.transportControls.skipToNext()
            true
        }.getOrDefault(false)
    }

    fun skipPrevious(): Boolean {
        val controller = activeController ?: return false
        return runCatching {
            controller.transportControls.skipToPrevious()
            true
        }.getOrDefault(false)
    }

    private fun tryRegisterSessionsListener() {
        if (!isPermissionGranted()) return
        runCatching {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
            mediaSessionManager?.addOnActiveSessionsChangedListener(
                sessionsChangedListener,
                listenerComponent,
                mainHandler,
            )
        }
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val chosen = controllers.firstOrNull { ctrl ->
            val st = ctrl.playbackState?.state
            (st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING) &&
                preferredPackage.isNotBlank() && ctrl.packageName == preferredPackage
        } ?: controllers.firstOrNull { ctrl ->
            val st = ctrl.playbackState?.state
            st == PlaybackState.STATE_PLAYING || st == PlaybackState.STATE_BUFFERING
        } ?: controllers.firstOrNull { ctrl ->
            preferredPackage.isNotBlank() && ctrl.packageName == preferredPackage
        } ?: controllers.firstOrNull { ctrl ->
            ctrl.metadata != null
        } ?: controllers.firstOrNull()

        if (chosen?.sessionToken != activeController?.sessionToken) {
            detachController()
            activeController = chosen
            runCatching {
                chosen?.registerCallback(controllerCallback, mainHandler)
            }
        }
        emitCurrentControllerState()
    }

    private fun detachController() {
        runCatching {
            activeController?.unregisterCallback(controllerCallback)
        }
        activeController = null
    }

    private fun emitCurrentControllerState() {
        val ctrl = activeController
        if (ctrl == null) {
            onMediaStateChanged(ActiveMediaState())
            return
        }
        val meta = ctrl.metadata
        val pkg = ctrl.packageName
        val appLabel = resolveAppLabel(pkg)
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?.takeIf { it.isNotBlank() }
            ?: appLabel
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_AUTHOR)
                ?.takeIf { it.isNotBlank() }
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
                ?.takeIf { it.isNotBlank() }
            ?: appLabel

        val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val scaledArt = rawArt?.let { bmp ->
            runCatching {
                val maxDim = 180
                if (bmp.width > maxDim || bmp.height > maxDim) {
                    val ratio = maxDim.toFloat() / maxOf(bmp.width, bmp.height).toFloat()
                    Bitmap.createScaledBitmap(
                        bmp,
                        (bmp.width * ratio).toInt().coerceAtLeast(1),
                        (bmp.height * ratio).toInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    bmp
                }.asImageBitmap()
            }.getOrNull()
        }

        val pbState = ctrl.playbackState?.state
        val playing = pbState == PlaybackState.STATE_PLAYING || pbState == PlaybackState.STATE_BUFFERING

        onMediaStateChanged(
            ActiveMediaState(
                title = title,
                artist = artist,
                appLabel = appLabel,
                packageName = pkg,
                isPlaying = playing,
                hasActiveSession = true,
                albumArt = scaledArt,
            )
        )
    }

    private fun resolveAppLabel(packageName: String?): String {
        if (packageName.isNullOrBlank()) return ""
        return runCatching {
            val pm = appContext.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        }.getOrDefault(packageName)
    }
}
