package com.example.redfilter

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat

class RedOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: RedOverlayView? = null

    companion object {
        const val ACTION_UPDATE = "com.example.redfilter.ACTION_UPDATE"
        const val EXTRA_RED = "extra_red"
        const val EXTRA_DIM = "extra_dim"
        private const val CHANNEL_ID = "red_filter_channel"
        private const val NOTIF_ID = 101
        private const val TAG = "RedOverlayService"
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification())
        attachOverlay()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_UPDATE) {
            val red = intent.getFloatExtra(EXTRA_RED, 1f)
            val dim = intent.getFloatExtra(EXTRA_DIM, 0.25f)
            overlayView?.apply {
                redStrength = red
                dimLevel = dim
            }
        } else if (intent != null) {
            overlayView?.apply {
                redStrength = intent.getFloatExtra(EXTRA_RED, 1f)
                dimLevel = intent.getFloatExtra(EXTRA_DIM, 0.25f)
            }
        }
        return START_STICKY
    }

    private fun attachOverlay() {
        if (overlayView != null) return

        val view = RedOverlayView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        try {
            windowManager.addView(view, params)
            overlayView = view
            Log.i(TAG, "Écran de filtre rouge ajouté.")
        } catch (e: Exception) {
            Log.e(TAG, "Impossible d'ajouter la vue de filtre à la fenêtre.", e)
            overlayView = null
        }
    }

    override fun onDestroy() {
        overlayView?.let { view ->
            try {
                windowManager.removeView(view)
                Log.i(TAG, "Écran de filtre rouge retiré.")
            } catch (e: Exception) {
                Log.e(TAG, "Impossible de retirer la vue de filtre de la fenêtre.", e)
            } finally {
                overlayView = null
            }
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Filtre Rouge OLED",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Filtre rouge OLED actif")
            .setContentText("Noirs préservés sur dalle OLED")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setOngoing(true)
            .build()
    }
}
