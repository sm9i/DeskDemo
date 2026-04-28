package net.neofaith.app.deskdemo

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat

class ScreenService : Service() {

    private var projection: MediaProjection? = null
    private var server: WsServer? = null

    val callback = object : MediaProjection.Callback() {
        override fun onStop() {
            println("停止录屏了")
            super.onStop()
        }

    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {

        startForeground(1, createNotification())

        val mgr = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager

        val resultCode = intent?.getIntExtra("resultCode", -1) ?: -1
        val data = intent?.getParcelableExtra<Intent>("data")


        if (resultCode == Activity.RESULT_OK && data != null) {

            projection = mgr.getMediaProjection(resultCode, data)

            projection?.registerCallback(callback, Handler(Looper.getMainLooper()))

            server = WsServer().apply { start() }

            ScreenStreamer(
                server!!,
                projection!!,
                720,
                1280,
                resources.displayMetrics.densityDpi
            )
        }

        return START_STICKY

    }

    override fun onDestroy() {
        projection?.unregisterCallback(callback)
        super.onDestroy()
    }

    private fun createNotification(): Notification {
        val channelId = "screen"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Screen Cast",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("投屏中")
            .setContentText("屏幕共享运行中")
            .setSmallIcon(android.R.drawable.presence_video_online)
            .build()
    }

    override fun onBind(p0: Intent?) = null
}
