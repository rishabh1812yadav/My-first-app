package com.study.lock

import android.app.*
import android.content.*
import android.media.RingtoneManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import java.util.Calendar

@Composable
fun CardsTab(s: Store) {
    var cards by remember { mutableStateOf(s.set("cards")) }
    var q by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    var open by remember { mutableStateOf("") }
    fun save(x: Set<String>) { cards = x; s.put("cards", x) }
    Column {
        OutlinedTextField(q, { q = it }, label = { Text("Sawaal") })
        OutlinedTextField(a, { a = it }, label = { Text("Jawab") })
        Button({ save(cards + "${q.trim()}\u001F${a.trim()}"); q = ""; a = "" },
            enabled = q.isNotBlank() && a.isNotBlank()) { Text("Card add") }
        LazyColumn {
            items(cards.sorted()) { c ->
                ListItem(
                    modifier = Modifier.clickable { open = if (open == c) "" else c },
                    headlineContent = { Text(c.substringBefore('\u001F')) },
                    supportingContent = {
                        Text(if (open == c) c.substringAfter('\u001F') else "Jawab dekhne ke liye tap karo")
                    },
                    trailingContent = { TextButton({ save(cards - c) }) { Text("Hatao") } })
            }
        }
    }
}

// Entry ka format: "HH:mm kaam"
fun alarmIntent(c: Context, e: String): PendingIntent = PendingIntent.getBroadcast(
    c, e.hashCode(), Intent(c, AlarmReceiver::class.java).setAction(e).putExtra("e", e),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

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
                android.media.AudioAttributes.Builder()
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM).build())
            enableVibration(true)
        })
        val n = Notification.Builder(c, "alarm")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Padhai ka time!").setContentText(e)
            .setAutoCancel(true).build()
        n.flags = n.flags or Notification.FLAG_INSISTENT // hatane tak bajta rahe
        nm.notify(e.hashCode(), n)
        schedule(c, e) // kal ke liye
    }
}

@Composable
fun ScheduleTab(s: Store) {
    val c = LocalContext.current
    var list by remember { mutableStateOf(s.set("alarms")) }
    var t by remember { mutableStateOf("") }
    fun save(x: Set<String>) { list = x; s.put("alarms", x) }
    Column {
        OutlinedTextField(t, { t = it }, label = { Text("Kya padhna hai") })
        Button({
            TimePickerDialog(c, { _, h, m ->
                val e = "%02d:%02d %s".format(h, m, t.trim())
                save(list + e); schedule(c, e); t = ""
            }, 6, 0, true).show()
        }, enabled = t.isNotBlank()) { Text("Time chuno (roz bajega)") }
        LazyColumn {
            items(list.sorted()) { e ->
                ListItem(headlineContent = { Text(e) }, trailingContent = {
                    TextButton({
                        c.getSystemService(AlarmManager::class.java).cancel(alarmIntent(c, e))
                        save(list - e)
                    }) { Text("Hatao") }
                })
            }
        }
    }
}
