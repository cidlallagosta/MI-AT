package com.example.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import android.widget.TextClock
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.navigation.AppIntents

/**
 * Optional persistent Coolwalk bottom dock overlay rendered via WindowManager
 * when the user enables "Mantener barra inferior flotante sobre otras apps".
 * Automatically hides while MI-AT itself is in the foreground to avoid double docks.
 */
class FloatingDockService : Service() {

    private var windowManager: WindowManager? = null
    private var dockView: View? = null
    private var currentRecents: List<String> = emptyList()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        instance = this
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        startForegroundSafe()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val recentsExtra = intent?.getStringArrayListExtra(EXTRA_RECENT_PACKAGES)
        if (recentsExtra != null) {
            currentRecents = recentsExtra
        }

        if (dockView == null) {
            attachDockView()
        } else if (recentsExtra != null) {
            refreshRecentIcons()
        }
        updateVisibilityForForeground()
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        detachDockView()
        if (instance === this) {
            instance = null
        }
    }

    private fun startForegroundSafe() {
        val channelId = "miat_floating_dock_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                channelId,
                getString(R.string.coolwalk_overlay_notif_channel),
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
            }
            nm?.createNotificationChannel(channel)
        }

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.coolwalk_overlay_notif_title))
            .setContentText(getString(R.string.coolwalk_overlay_notif_text))
            .setContentIntent(pi)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        }
    }

    private fun attachDockView() {
        val wm = windowManager ?: return
        val heightPx = dp(64)
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            heightPx,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM
        }

        val root = buildDockLayout()
        dockView = root
        runCatching {
            wm.addView(root, params)
        }.onFailure {
            dockView = null
            stopSelf()
        }
    }

    private fun detachDockView() {
        val view = dockView ?: return
        runCatching { windowManager?.removeView(view) }
        dockView = null
    }

    private fun buildDockLayout(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(6), dp(18), dp(6))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E816181D"))
                setStroke(dp(1), Color.parseColor("#30FFFFFF"))
            }

            // Left: Grid/Dashboard toggle button -> opens MI-AT Drawer
            addView(
                makeIconButton(
                    iconRes = android.R.drawable.ic_dialog_dialer,
                    contentDesc = getString(R.string.coolwalk_dock_apps),
                    bgColor = Color.parseColor("#2A2F3B"),
                ) {
                    openMiAtAction(EXTRA_OPEN_DRAWER)
                }
            )
            addView(Space(this@FloatingDockService), LinearLayout.LayoutParams(dp(10), 0))

            // Left: Mic / Voice assistant
            addView(
                makeIconButton(
                    iconRes = android.R.drawable.ic_btn_speak_now,
                    contentDesc = getString(R.string.coolwalk_dock_mic),
                    bgColor = Color.parseColor("#254A8F"),
                ) {
                    AppIntents.openVoiceAssistantOrRecognizer(this@FloatingDockService)
                }
            )

            // Center spacer + recents container
            val centerContainer = LinearLayout(this@FloatingDockService).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                tag = TAG_RECENTS_CONTAINER
            }
            addView(
                centerContainer,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f),
            )
            populateRecents(centerContainer)

            // Right: Digital 24h clock
            val clock = TextClock(this@FloatingDockService).apply {
                format24Hour = "HH:mm"
                format12Hour = "HH:mm"
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
                setTypeface(typeface, Typeface.BOLD)
                setOnClickListener { openMiAtAction(EXTRA_OPEN_DASHBOARD) }
            }
            addView(clock)
        }
    }

    private fun refreshRecentIcons() {
        val container = dockView?.findViewWithTag<LinearLayout>(TAG_RECENTS_CONTAINER) ?: return
        container.removeAllViews()
        populateRecents(container)
    }

    private fun populateRecents(container: LinearLayout) {
        val items = currentRecents.take(4)
        for (pkg in items) {
            val iconDrawable = runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull()
                ?: continue
            val btn = ImageButton(this).apply {
                scaleType = ImageView.ScaleType.FIT_CENTER
                setPadding(dp(4), dp(4), dp(4), dp(4))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor("#26FFFFFF"))
                }
                setImageDrawable(iconDrawable)
                contentDescription = pkg
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply {
                    marginStart = dp(8)
                    marginEnd = dp(8)
                }
                setOnClickListener {
                    val launch = packageManager.getLaunchIntentForPackage(pkg)
                    if (launch != null) {
                        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        runCatching { startActivity(launch) }
                    }
                }
            }
            container.addView(btn)
        }

        // Fixed Settings gear button
        val settingsBtn = makeIconButton(
            iconRes = android.R.drawable.ic_menu_preferences,
            contentDesc = getString(R.string.coolwalk_dock_settings),
            bgColor = Color.parseColor("#2A2F3B"),
        ) {
            openMiAtAction(EXTRA_OPEN_SETTINGS)
        }
        (settingsBtn.layoutParams as LinearLayout.LayoutParams).apply {
            marginStart = dp(8)
            marginEnd = dp(8)
        }
        container.addView(settingsBtn)
    }

    private fun makeIconButton(
        iconRes: Int,
        contentDesc: String,
        bgColor: Int,
        onClick: () -> Unit,
    ): ImageButton {
        return ImageButton(this).apply {
            setImageResource(iconRes)
            setColorFilter(Color.WHITE)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            this.contentDescription = contentDesc
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(bgColor)
            }
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            setOnClickListener { onClick() }
        }
    }

    private fun openMiAtAction(actionExtra: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NAVIGATION_ACTION, actionExtra)
        }
        runCatching { startActivity(intent) }
    }

    private fun updateVisibilityForForeground() {
        dockView?.visibility = if (isAppInForeground) View.GONE else View.VISIBLE
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
    }

    companion object {
        private const val NOTIFICATION_ID = 4108
        private const val TAG_RECENTS_CONTAINER = "recents_container"
        const val EXTRA_RECENT_PACKAGES = "extra_recent_packages"
        const val EXTRA_NAVIGATION_ACTION = "extra_navigation_action"
        const val EXTRA_OPEN_DRAWER = "open_drawer"
        const val EXTRA_OPEN_DASHBOARD = "open_dashboard"
        const val EXTRA_OPEN_SETTINGS = "open_settings"

        @Volatile
        private var isAppInForeground: Boolean = true

        @Volatile
        private var instance: FloatingDockService? = null

        fun setAppInForeground(inForeground: Boolean) {
            isAppInForeground = inForeground
            instance?.let { svc ->
                svc.dockView?.post { svc.updateVisibilityForForeground() }
            }
        }

        fun sync(context: Context, enabled: Boolean, recents: List<String>) {
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, FloatingDockService::class.java).apply {
                putStringArrayListExtra(EXTRA_RECENT_PACKAGES, ArrayList(recents))
            }
            if (enabled && Settings.canDrawOverlays(appCtx)) {
                runCatching {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        appCtx.startForegroundService(intent)
                    } else {
                        appCtx.startService(intent)
                    }
                }
            } else {
                runCatching { appCtx.stopService(Intent(appCtx, FloatingDockService::class.java)) }
            }
        }
    }
}
