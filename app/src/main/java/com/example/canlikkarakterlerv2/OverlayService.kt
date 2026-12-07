
package com.example.canlikkarakterlerv2

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.ImageView
import android.widget.Toast

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var characterView: ImageView? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        val imageUri = intent?.data
        if (imageUri == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        showCharacter(imageUri)
        return START_NOT_STICKY
    }

    private fun showCharacter(uri: Uri) {
        removeCharacter()

        val image = ImageView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageURI(uri)
        }

        val params = WindowManager.LayoutParams(
            dp(120),
            dp(90),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = dp(8)
            y = dp(30)
        }

        try {
            windowManager.addView(image, params)
            characterView = image
        } catch (e: Exception) {
            Toast.makeText(this, "Karakter gösterilemedi", Toast.LENGTH_SHORT).show()
            stopSelf()
        }
    }

    private fun removeCharacter() {
        characterView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        characterView = null
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onDestroy() {
        removeCharacter()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
