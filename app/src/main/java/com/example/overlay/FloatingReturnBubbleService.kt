package com.example.overlay

import android.annotation.SuppressLint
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
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Space
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * Zlink5 / Android Auto style draggable translucent floating pill anchored to the left edge
 * while a navigation app (Google Maps, iGO, Waze, Sygic, OsmAnd) is open in front.
 *
 * Controls inside the pill:
 *  - Return to MI🤖AT split dashboard (without closing the active nav route or audio)
 *  - Mini Play / Pause button (AudioManager + targeted ACTION_MEDIA_BUTTON to linked media app)
 *  - Mini Skip Next button
 *
 * Automatically hides while MI🤖AT itself is in the foreground.
 */
class FloatingReturnBubbleService : Service() {

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var linkedMediaPackage: String = ""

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

        val mediaPkg = intent?.getStringExtra(EXTRA_LINKED_MEDIA_PACKAGE)
        if (mediaPkg != null) {
            linkedMediaPackage = mediaPkg
        }

        if (bubbleView == null) {
            attachBubbleView()
        }
        updateVisibilityForForeground()
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        detachBubbleView()
        if (instance === this) {
            instance = null
        }
    }

    private fun startForegroundSafe() {
        val channelId = "miat_return_bubble_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                channelId,
                getString(R.string.coolwalk_return_bubble_notif_title),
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
            putExtra(FloatingDockService.EXTRA_NAVIGATION_ACTION, FloatingDockService.EXTRA_OPEN_DASHBOARD)
        }
        val pi = PendingIntent.getActivity(
            this,
            101,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.coolwalk_return_bubble_notif_title))
            .setContentText(getString(R.string.coolwalk_return_bubble_notif_text))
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

    @SuppressLint("ClickableViewAccessibility")
    private fun attachBubbleView() {
        val wm = windowManager ?: return
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.START or Gravity.CENTER_VERTICAL
            x = dp(10)
            y = 0
        }
        bubbleParams = params

        val root = buildBubbleLayout()
        root.setOnTouchListener(createDragTouchListener(params))

        bubbleView = root
        runCatching {
            wm.addView(root, params)
        }.onFailure {
            bubbleView = null
            stopSelf()
        }
    }

    private fun detachBubbleView() {
        val view = bubbleView ?: return
        runCatching { windowManager?.removeView(view) }
        bubbleView = null
        bubbleParams = null
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildBubbleLayout(): LinearLayout {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(7), dp(10), dp(7), dp(10))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(28).toFloat()
                setColor(Color.parseColor("#CC141820"))
                setStroke(dp(1), Color.parseColor("#55FFFFFF"))
            }
            elevation = dp(8).toFloat()
        }

        // Subtle drag handle bar at top
        val handle = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(4).toFloat()
                setColor(Color.parseColor("#66FFFFFF"))
            }
            layoutParams = LinearLayout.LayoutParams(dp(24), dp(4)).apply {
                bottomMargin = dp(8)
            }
        }
        container.addView(handle)

        // 1. Return to MI🤖AT Split Dashboard button (grid/home icon)
        val returnBtn = makePillButton(
            iconRes = android.R.drawable.ic_dialog_dialer,
            bgColor = Color.parseColor("#FF2563EB"),
            contentDesc = getString(R.string.coolwalk_return_bubble_cd),
        ) {
            returnToDashboard()
        }
        container.addView(returnBtn)
        container.addView(Space(this), LinearLayout.LayoutParams(0, dp(8)))

        // 2. Mini Play/Pause button for Audible / Spotify / active media
        val playPauseBtn = makePillButton(
            iconRes = android.R.drawable.ic_media_play,
            bgColor = Color.parseColor("#33FFFFFF"),
            contentDesc = getString(R.string.coolwalk_return_play_pause_cd),
        ) {
            dispatchMediaCommand(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
        container.addView(playPauseBtn)
        container.addView(Space(this), LinearLayout.LayoutParams(0, dp(8)))

        // 3. Mini Next track button
        val nextBtn = makePillButton(
            iconRes = android.R.drawable.ic_media_next,
            bgColor = Color.parseColor("#26FFFFFF"),
            contentDesc = getString(R.string.coolwalk_return_next_cd),
        ) {
            dispatchMediaCommand(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
        container.addView(nextBtn)

        return container
    }

    private fun makePillButton(
        iconRes: Int,
        bgColor: Int,
        contentDesc: String,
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

    private fun createDragTouchListener(params: WindowManager.LayoutParams): View.OnTouchListener {
        var initialX = 0
        var initialY = 0
        var touchStartX = 0f
        var touchStartY = 0f
        var dragging = false
        val slop = dp(6)

        return View.OnTouchListener { view, event ->
            val wm = windowManager ?: return@OnTouchListener false
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchStartX = event.rawX
                    touchStartY = event.rawY
                    dragging = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchStartX).toInt()
                    val dy = (event.rawY - touchStartY).toInt()
                    if (dragging || kotlin.math.abs(dx) > slop || kotlin.math.abs(dy) > slop) {
                        dragging = true
                        params.x = (initialX + dx).coerceAtLeast(0)
                        params.y = initialY + dy
                        runCatching { wm.updateViewLayout(view, params) }
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (!dragging) {
                        view.performClick()
                    }
                    true
                }
                else -> false
            }
        }
    }

    private fun returnToDashboard() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
            putExtra(
                FloatingDockService.EXTRA_NAVIGATION_ACTION,
                FloatingDockService.EXTRA_OPEN_DASHBOARD,
            )
        }
        runCatching { startActivity(intent) }
    }

    private fun dispatchMediaCommand(keyCode: Int) {
        val am = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val eventTime = SystemClock.uptimeMillis()
        val down = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0)
        val up = KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0)

        if (am != null) {
            runCatching {
                am.dispatchMediaKeyEvent(down)
                am.dispatchMediaKeyEvent(up)
            }
        }

        val targetPkg = linkedMediaPackage
        if (targetPkg.isNotBlank()) {
            runCatching {
                sendBroadcast(
                    Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                        setPackage(targetPkg)
                        putExtra(Intent.EXTRA_KEY_EVENT, down)
                    }
                )
                sendBroadcast(
                    Intent(Intent.ACTION_MEDIA_BUTTON).apply {
                        setPackage(targetPkg)
                        putExtra(Intent.EXTRA_KEY_EVENT, up)
                    }
                )
            }
        }
    }

    private fun updateVisibilityForForeground() {
        bubbleView?.visibility = if (isAppInForeground) View.GONE else View.VISIBLE
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
    }

    companion object {
        private const val NOTIFICATION_ID = 4110
        const val EXTRA_LINKED_MEDIA_PACKAGE = "extra_linked_media_package"

        @Volatile
        private var isAppInForeground: Boolean = true

        @Volatile
        private var instance: FloatingReturnBubbleService? = null

        fun setAppInForeground(inForeground: Boolean) {
            isAppInForeground = inForeground
            instance?.let { svc ->
                svc.bubbleView?.post { svc.updateVisibilityForForeground() }
            }
        }

        fun sync(
            context: Context,
            enabled: Boolean,
            linkedMediaPackage: String,
        ) {
            val appCtx = context.applicationContext
            val intent = Intent(appCtx, FloatingReturnBubbleService::class.java).apply {
                putExtra(EXTRA_LINKED_MEDIA_PACKAGE, linkedMediaPackage)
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
                runCatching { appCtx.stopService(intent) }
            }
        }
    }
}
