package com.play8.videoplayer.receiver

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.play8.videoplayer.Play8App
import com.play8.videoplayer.R
import com.play8.videoplayer.ui.MainActivity

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Play8 Watch Reminder"
        val note = intent.getStringExtra("note") ?: "Time to watch your scheduled video or lecture."
        val isAlarm = intent.getBooleanExtra("isAlarm", false)
        val id = intent.getIntExtra("id", 1001)
        val ringtoneUriStr = intent.getStringExtra("ringtoneUri")

        val openIntent = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val channel = if (isAlarm) Play8App.CHANNEL_ALARM else Play8App.CHANNEL_REMINDER
        val soundUri: Uri? = when {
            !ringtoneUriStr.isNullOrBlank() -> runCatching { Uri.parse(ringtoneUriStr) }.getOrNull()
            isAlarm -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            else -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }

        val notif = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.mipmap.ic_launcher_0)
            .setContentTitle(if (isAlarm) "⏰ $title" else "🎬 $title")
            .setContentText(note)
            .setStyle(NotificationCompat.BigTextStyle().bigText(note))
            .setPriority(if (isAlarm) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(if (isAlarm) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .apply { if (soundUri != null) setSound(soundUri) }
            .setContentIntent(openIntent)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(id, notif)

        if (isAlarm && soundUri != null) {
            runCatching {
                RingtoneManager.getRingtone(context, soundUri)?.play()
            }
        }
    }
}
