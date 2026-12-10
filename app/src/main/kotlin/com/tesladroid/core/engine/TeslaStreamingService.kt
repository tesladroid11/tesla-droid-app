package com.tesladroid.core.engine

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.tesladroid.MainActivity
import com.tesladroid.R

/**
 * Foreground wrapper that keeps the process alive while the native CaptureService streams a
 * Shizuku/ADB virtual display -> MediaCodec (H.264/H.265) -> WebSocket server (port 8443).
 */
class TeslaStreamingService : Service() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                if (!startForegroundSafely()) {
                    stopSelf()
                    return START_NOT_STICKY
                }
            }
        }
        // A sticky restart would replay START without the user-initiated context and crash-loop.
        return START_NOT_STICKY
    }

    /**
     * This wrapper only keeps the process foreground while the native CaptureService captures a
     * Shizuku/ADB virtual display, so it must never claim the mediaProjection type: that type needs
     * a user-granted MediaProjection token and throws a SecurityException otherwise.
     */
    private fun startForegroundSafely(): Boolean {
        val notification = buildForegroundNotification()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            return try {
                startForeground(NOTIFICATION_ID, notification)
                true
            } catch (t: Throwable) {
                Log.e(TAG, "startForeground failed: ${t.message}", t)
                false
            }
        }

        val typeCandidates = buildList {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                add(ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
            }
            add(ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        }
        for (type in typeCandidates) {
            try {
                startForeground(NOTIFICATION_ID, notification, type)
                return true
            } catch (t: Throwable) {
                Log.w(TAG, "startForeground with type=$type rejected: ${t.message}")
            }
        }
        Log.e(TAG, "Unable to start TeslaStreamingService in the foreground; stopping.")
        return false
    }

    override fun onDestroy() {
        super.onDestroy()
        CoreEngineBridge.instance.stopStreaming(this)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "TeslaDroid Stream Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Active screen stream to Tesla vehicle browser"
                setShowBadge(false)
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildForegroundNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("TeslaDroid")
            .setContentText("Port 8443 (WSS/HTTPS) • Video stream to Tesla")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    companion object {
        private const val TAG = "TeslaStreamingService"
        const val CHANNEL_ID = "tesladroid_streaming_channel"
        const val NOTIFICATION_ID = 4042

        const val ACTION_START = "com.tesladroid.action.START_STREAM"
        const val ACTION_STOP = "com.tesladroid.action.STOP_STREAM"

        const val EXTRA_RESULT_CODE = "extra_result_code"
        const val EXTRA_DATA = "extra_data"
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_QUALITY = "extra_quality"
        const val EXTRA_AUDIO_MODE = "extra_audio_mode"
    }
}
