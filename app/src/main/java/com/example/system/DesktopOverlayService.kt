package com.example.system

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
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
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.DesktopPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Persistent PC Mode service that keeps Windows 11 active even when the user opens external apps
 * or games. When Display Over Other Apps (SYSTEM_ALERT_WINDOW) is granted, it provides:
 * 1) A real system-wide Landscape orientation enforcer view (0x0 non-touchable overlay).
 * 2) A compact, draggable Windows 11 floating taskbar pill to jump back to Desktop, toggle
 *    landscape lock, or explicitly turn PC Mode OFF.
 */
class DesktopOverlayService : Service() {

    companion object {
        const val ACTION_START_OR_UPDATE = "com.example.action.START_OR_UPDATE_PC_OVERLAY"
        const val ACTION_STOP_PC_MODE = "com.example.action.STOP_PC_MODE"
        const val ACTION_TOGGLE_ROTATION = "com.example.action.TOGGLE_ROTATION_LOCK"

        const val EXTRA_SHOW_FLOATING_BAR = "extra_show_floating_bar"
        const val EXTRA_FORCE_LANDSCAPE = "extra_force_landscape"
        const val EXTRA_ROTATION_LOCKED = "extra_rotation_locked"

        private const val CHANNEL_ID = "win11_pc_mode_channel"
        private const val NOTIFICATION_ID = 1101

        fun syncState(
            context: Context,
            isPcMode: Boolean,
            showFloatingBar: Boolean,
            forceLandscape: Boolean,
            rotationLocked: Boolean,
        ) {
            if (!isPcMode) {
                runCatching {
                    context.stopService(Intent(context, DesktopOverlayService::class.java))
                }
                return
            }
            val intent = Intent(context, DesktopOverlayService::class.java).apply {
                action = ACTION_START_OR_UPDATE
                putExtra(EXTRA_SHOW_FLOATING_BAR, showFloatingBar)
                putExtra(EXTRA_FORCE_LANDSCAPE, forceLandscape)
                putExtra(EXTRA_ROTATION_LOCKED, rotationLocked)
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var windowManager: WindowManager? = null
    private var rotationOverlayView: View? = null
    private var floatingBarView: View? = null
    private var floatingParams: WindowManager.LayoutParams? = null
    private var isExpanded = false

    private var showFloatingBar = true
    private var forceLandscape = true
    private var rotationLocked = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_PC_MODE -> {
                serviceScope.launch {
                    DesktopPreferences(applicationContext).setPcMode(false)
                    removeAllOverlays()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
                // Notify running MainActivity if alive
                val exitIntent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    putExtra(MainActivity.EXTRA_EXIT_PC_MODE, true)
                }
                runCatching { startActivity(exitIntent) }
                return START_NOT_STICKY
            }
            ACTION_TOGGLE_ROTATION -> {
                forceLandscape = !forceLandscape
                serviceScope.launch {
                    DesktopPreferences(applicationContext).setForceSystemLandscape(forceLandscape)
                }
                startAsForeground()
                updateOverlays()
                return START_STICKY
            }
            else -> {
                if (intent != null) {
                    showFloatingBar = intent.getBooleanExtra(EXTRA_SHOW_FLOATING_BAR, showFloatingBar)
                    forceLandscape = intent.getBooleanExtra(EXTRA_FORCE_LANDSCAPE, forceLandscape)
                    rotationLocked = intent.getBooleanExtra(EXTRA_ROTATION_LOCKED, rotationLocked)
                }
                startAsForeground()
                updateOverlays()
                return START_STICKY
            }
        }
    }

    override fun onDestroy() {
        removeAllOverlays()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startAsForeground() {
        val notification = buildNotification()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: Exception) {
            // Gracefully ignore FGS restrictions if OS temporarily denies launch.
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PC Mode Active",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "Keeps Windows 11 Desktop Mode and Landscape lock active"
                setShowBadge(false)
            }
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openDesktopIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val turnOffIntent = PendingIntent.getService(
            this,
            11,
            Intent(this, DesktopOverlayService::class.java).apply {
                action = ACTION_STOP_PC_MODE
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val statusText = buildString {
            append(if (forceLandscape) "Landscape locked" else "Free rotation")
            if (Settings.canDrawOverlays(this@DesktopOverlayService) && showFloatingBar) {
                append(" • Floating bar ON")
            } else {
                append(" • Tap to open Desktop")
            }
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Win11 PC Mode is ON")
            .setContentText(statusText)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openDesktopIntent)
            .addAction(0, "Desktop", openDesktopIntent)
            .addAction(0, "Turn Off PC", turnOffIntent)
            .build()
    }

    private fun updateOverlays() {
        if (!Settings.canDrawOverlays(this)) {
            removeAllOverlays()
            return
        }
        updateRotationOverlay()
        updateFloatingBar()
    }

    private fun updateRotationOverlay() {
        val wm = windowManager ?: return
        if (!forceLandscape) {
            rotationOverlayView?.let { runCatching { wm.removeView(it) } }
            rotationOverlayView = null
            return
        }

        val targetOrientation = if (rotationLocked) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }

        val existing = rotationOverlayView
        if (existing != null) {
            val lp = existing.layoutParams as? WindowManager.LayoutParams
            if (lp != null && lp.screenOrientation != targetOrientation) {
                lp.screenOrientation = targetOrientation
                runCatching { wm.updateViewLayout(existing, lp) }
            }
            return
        }

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
        }

        val params = WindowManager.LayoutParams(
            0,
            0,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            screenOrientation = targetOrientation
            gravity = Gravity.TOP or Gravity.START
        }

        val view = View(this)
        val added = runCatching {
            wm.addView(view, params)
            true
        }.getOrDefault(false)
        if (added) {
            rotationOverlayView = view
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun updateFloatingBar() {
        val wm = windowManager ?: return
        if (!showFloatingBar) {
            floatingBarView?.let { runCatching { wm.removeView(it) } }
            floatingBarView = null
            return
        }

        if (floatingBarView != null) {
            refreshFloatingBarContent()
            return
        }

        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(12)
            y = dp(72)
        }
        floatingParams = params

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(5), dp(8), dp(5))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(16).toFloat()
                setColor(Color.parseColor("#E6131A27"))
                setStroke(dp(1), Color.parseColor("#6660CDFF"))
            }
            elevation = dp(8).toFloat()
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            val lp = floatingParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = lp.x
                    initialY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (kotlin.math.abs(dx) > 6 || kotlin.math.abs(dy) > 6) {
                        moved = true
                        lp.x = initialX + dx
                        lp.y = initialY + dy
                        runCatching { wm.updateViewLayout(container, lp) }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved && !isExpanded) {
                        isExpanded = true
                        refreshFloatingBarContent()
                    }
                    true
                }
                else -> false
            }
        }

        val added = runCatching {
            wm.addView(container, params)
            true
        }.getOrDefault(false)
        if (added) {
            floatingBarView = container
            refreshFloatingBarContent()
        }
    }

    private fun refreshFloatingBarContent() {
        val bar = floatingBarView as? LinearLayout ?: return
        bar.removeAllViews()

        if (!isExpanded) {
            bar.addView(
                makePillButton("⊞  Win11", "#60CDFF") {
                    isExpanded = true
                    refreshFloatingBarContent()
                }
            )
            return
        }

        // Expanded compact floating Windows 11 control bar
        bar.addView(
            makePillButton("⊞ Desktop", "#60CDFF") {
                isExpanded = false
                refreshFloatingBarContent()
                val intent = Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                runCatching { startActivity(intent) }
            }
        )
        bar.addView(spacer(dp(6)))
        bar.addView(
            makePillButton(if (forceLandscape) "⟳ Land" else "⟳ Free", if (forceLandscape) "#3CCB7F" else "#A7B4C9") {
                forceLandscape = !forceLandscape
                serviceScope.launch {
                    DesktopPreferences(applicationContext).setForceSystemLandscape(forceLandscape)
                }
                startAsForeground()
                updateRotationOverlay()
                refreshFloatingBarContent()
            }
        )
        bar.addView(spacer(dp(6)))
        bar.addView(
            makePillButton("⏻ Off", "#FF6B6B") {
                val stop = Intent(this, DesktopOverlayService::class.java).apply {
                    action = ACTION_STOP_PC_MODE
                }
                runCatching { startService(stop) }
            }
        )
        bar.addView(spacer(dp(6)))
        bar.addView(
            makePillButton("✕", "#A7B4C9") {
                isExpanded = false
                refreshFloatingBarContent()
            }
        )
    }

    private fun makePillButton(text: String, hexColor: String, onClick: () -> Unit): TextView {
        return TextView(this).apply {
            this.text = text
            setTextColor(Color.parseColor(hexColor))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(8), dp(4), dp(8), dp(4))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(10).toFloat()
                setColor(Color.parseColor("#24FFFFFF"))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun spacer(widthPx: Int): View {
        return View(this).apply {
            layoutParams = LinearLayout.LayoutParams(widthPx, 1)
        }
    }

    private fun removeAllOverlays() {
        val wm = windowManager ?: return
        rotationOverlayView?.let { runCatching { wm.removeView(it) } }
        rotationOverlayView = null
        floatingBarView?.let { runCatching { wm.removeView(it) } }
        floatingBarView = null
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
    }
}
