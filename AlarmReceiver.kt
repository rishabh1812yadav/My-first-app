package com.study.lock

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import java.util.Calendar

fun alarmIntent(c: Context, e: String): PendingIntent = PendingIntent.getBroadcast(
    c, e.hashCode(), Intent(c, AlarmReceiver::class.java).setAction(e).putExtra("e", e),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

fun schedule(c: Context, e: String) {
    val time = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, e.substring(0, 2).toInt())
        set(Calendar.MINUTE, e.substring(3, 5).toInt())
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
    val pi = alarmIntent(c, e)
    c.getSystemService(AlarmManager::class.java)
        .setAlarmClock(AlarmManager.AlarmClockInfo(time, pi), pi)
}

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (i.action == Intent.ACTION_BOOT_COMPLETED) {
            Store(c).set("alarms").forEach { schedule(c, it) }
            return
        }
        val e = i.getStringExtra("e") ?: return
        val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("alarm", "Study alarm",
            NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
        })
        val n = Notification.Builder(c, "alarm")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Padhai ka time! ⏰")
            .setContentText(e.substring(6))
            .setAutoCancel(true).build()
        n.flags = n.flags or Notification.FLAG_INSISTENT
        nm.notify(e.hashCode(), n)
        schedule(c, e)
    }
}
