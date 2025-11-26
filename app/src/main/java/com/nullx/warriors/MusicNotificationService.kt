package com.nullx.warriors
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import io.flutter.embedding.android.FlutterActivity
import io.flutter.plugin.common.MethodChannel
class MusicNotificationService(private val context: Context) {
    private val channelId = "music_player_channel"
    private val notificationId = 1
    private var notificationManager: NotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Music Player",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Music player notifications"
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(
        title: String,
        artist: String,
        isPlaying: Boolean,
        duration: Int,
        position: Int,
        result: MethodChannel.Result
    ) {
        val intent = Intent(context, FlutterActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Create play/pause action
        val playPauseAction = NotificationCompat.Action(
            if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
            if (isPlaying) "Pause" else "Play",
            getPlayPausePendingIntent()
        )

        // Create stop action
        val stopAction = NotificationCompat.Action(
            R.drawable.ic_stop,
            "Stop",
            getStopPendingIntent()
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle(title)
            .setContentText(artist)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(stopAction)
            .addAction(playPauseAction)
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle()
                .setShowActionsInCompactView(0, 1)
            )
            .build()

        notificationManager.notify(notificationId, notification)
        result.success(null)
    }

    fun updateNotification(
        title: String,
        artist: String,
        isPlaying: Boolean,
        duration: Int,
        position: Int,
        result: MethodChannel.Result
    ) {
        showNotification(title, artist, isPlaying, duration, position, result)
    }

    fun removeNotification(result: MethodChannel.Result) {
        notificationManager.cancel(notificationId)
        result.success(null)
    }

    private fun getPlayPausePendingIntent(): PendingIntent {
        val intent = Intent(context, MusicNotificationReceiver::class.java).apply {
            action = "PLAY_PAUSE"
        }
        return PendingIntent.getBroadcast(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun getStopPendingIntent(): PendingIntent {
        val intent = Intent(context, MusicNotificationReceiver::class.java).apply {
            action = "STOP"
        }
        return PendingIntent.getBroadcast(
            context,
            2,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
