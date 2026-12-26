package com.play8.videoplayer.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.play8.videoplayer.receiver.ReminderReceiver

object ReminderScheduler {
    fun schedule(
        context: Context,
        id: Int,
        title: String,
        note: String,
        triggerAtMs: Long,
        isAlarm: Boolean,
        ringtoneUri: String? = null
    ) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("id", id)
            putExtra("title", title)
            putExtra("note", note)
            putExtra("isAlarm", isAlarm)
            putExtra("ringtoneUri", ringtoneUri)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        runCatching {
            if (isAlarm) {
                val showIntent = PendingIntent.getActivity(
                    context,
                    id + 50000,
                    Intent(context, com.play8.videoplayer.ui.MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
                am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMs, showIntent), pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
            }
        }
    }
}
