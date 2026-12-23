package com.bibekgc09stack.socialshop

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/**
 * Foreground service required before MediaProjection capture starts on Android 10+.
 * Started only after the user grants screen-capture consent (Android 14+ requirement);
 * stopped when sharing ends, is cancelled, or the call screen is closed.
 */
class ScreenShareService : Service() {

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Screen sharing",
                NotificationManager.IMPORTANCE_LOW,
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("BSL screen sharing")
            .setContentText("Your screen is being shared during a call")
            .setSmallIcon(android.R.drawable.ic_menu_share)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        val callback = onStarted
        onStarted = null
        callback?.invoke()
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        onStarted = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "bsl_screen_share"
        private const val NOTIFICATION_ID = 4102

        /** Callback is invoked on the main thread after startForeground() has completed. */
        private var onStarted: (() -> Unit)? = null

        fun start(context: Context, onStarted: () -> Unit = {}) {
            Companion.onStarted = onStarted
            val intent = Intent(context, ScreenShareService::class.java)
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            onStarted = null
            context.stopService(Intent(context, ScreenShareService::class.java))
        }
    }
}
