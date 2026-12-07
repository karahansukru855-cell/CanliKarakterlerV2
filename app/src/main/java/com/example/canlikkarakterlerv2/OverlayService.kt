
package com.example.canlikkarakterlerv2

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: FrameLayout? = null
    private var batteryText: TextView? = null

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateBattery()
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        registerReceiver(
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val uri = intent?.data ?: CharacterRepository.getImage(this)

        if (uri == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        showCharacter(uri)
        return START_NOT_STICKY
    }

    private fun showCharacter(uri: Uri) {
        removeOverlay()

        val size = OverlaySettings.getSize(this)
        val x = OverlaySettings.getX(this)
        val y = OverlaySettings.getY(this)

        val container = FrameLayout(this)

        val character = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageURI(uri)
            contentDescription = "Ekran karakteri"
        }

        container.addView(
            character,
            FrameLayout.LayoutParams(
                dp(size),
                dp(size)
            )
        )

        batteryText = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 11f
            setPadding(dp(6), dp(3), dp(6), dp(3))
            setBackgroundColor(Color.argb(210, 35, 25, 65))
        }

        val batteryParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        )

        container.addView(batteryText, batteryParams)

        overlayView = container

        val params = WindowManager.LayoutParams(
            dp(size),
            dp(size),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            this.x = dp(x)
            this.y = dp(y)
        }

        try {
            windowManager.addView(container, params)
            updateBattery()
        } catch (_: Exception) {
            overlayView = null
            stopSelf()
        }
    }

    private fun updateBattery() {
        val mode = OverlaySettings.getBatteryMode(this)
        val realLevel = BatteryHelper.getBatteryLevel(this)
        val customLevel = OverlaySettings.getCustomBattery(this)

        val text = when (mode) {
            0 -> if (realLevel >= 0) "Pil: $realLevel%" else "Pil: --%"
            1 -> "Pil: $customLevel%"
            else -> {
                if (realLevel >= 0) {
                    "Gerçek: $realLevel% | Özel: $customLevel%"
                } else {
                    "Özel: $customLevel%"
                }
            }
        }

        batteryText?.text = text
        batteryText?.visibility =
            if (mode == 0 || mode == 1 || mode == 2) {
                android.view.View.VISIBLE
            } else {
                android.view.View.GONE
            }
    }

    private fun removeOverlay() {
        overlayView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        overlayView = null
        batteryText = null
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        removeOverlay()

        try {
            unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {
        }

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP =
            "com.example.canlikkarakterlerv2.STOP_OVERLAY"
    }
}
