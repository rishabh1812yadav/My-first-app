package com.study.lock

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val s = Store(this)
        if (android.os.Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName to it.loadLabel(packageManager).toString() }
            .filter { it.first != packageName }
            .distinctBy { it.first }.sortedBy { it.second.lowercase() }
        setContent {
            MaterialTheme { Surface(Modifier.fillMaxSize()) { App(s, apps) {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            } } }
        }
    }
}

@Composable
fun App(s: Store, apps: List<Pair<String, String>>, openSettings: () -> Unit) {
    var ready by remember { mutableStateOf(s.hasPass()) }
    var tab by remember { mutableIntStateOf(0) }
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val guard: (() -> Unit) -> Unit = { pending = it }

    Column(Modifier.safeDrawingPadding().padding(12.dp)) {
        if (!ready) {
            var p by remember { mutableStateOf("") }
            Text("Password banao (limit hatane ke liye)")
            OutlinedTextField(p, { p = it })
            Button({ s.setPass(p); ready = true }, enabled = p.length >= 4) { Text("Save") }
        } else {
            ScrollableTabRow(tab, edgePadding = 0.dp) {
                listOf("Apps", "Sites", "Syllabus", "To-do", "Cards", "Alarm").forEachIndexed { i, t ->
                    Tab(tab == i, { tab = i }, text = { Text(t) })
                }
            }
            when (tab) {
                0 -> AppsTab(s, apps, guard, openSettings)
                1 -> SitesTab(s, guard)
                2 -> SyllabusTab(s)
                3 -> TodoTab(s)
                4 -> CardsTab(s)
                else -> ScheduleTab(s)
            }
        }
    }

    pending?.let { action ->
        var p by remember { mutableStateOf("") }
        var wrong by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Password daalo") },
            text = { Column {
                OutlinedTextField(p, { p = it })
                if (wrong) Text("Galat password")
            } },
            confirmButton = { TextButton({
                if (s.checkPass(p)) { action(); pending = null } else wrong = true
            }) { Text("OK") } }
        )
    }
}

@Composable
fun AppsTab(s: Store, apps: List<Pair<String, String>>,
            guard: (() -> Unit) -> Unit, openSettings: () -> Unit) {
    var version by remember { mutableIntStateOf(0) }
    var edit by remember { mutableStateOf<Pair<String, String>?>(null) }
    var q by remember { mutableStateOf("") }

    key(version) {
        Column {
            Button(openSettings) { Text("Accessibility ON karo") }
            val left = (s.focusUntil - System.currentTimeMillis()) / 60000
            Text(if (left > 0) "Focus: $left min baaki" else "Focus lock (limit wale apps band)")
            Row {
                listOf(25, 50, 90).forEach { m ->
                    TextButton({
                        s.focusUntil = maxOf(s.focusUntil, System.currentTimeMillis() + m * 60000L)
                        version++
                    }) { Text("$m min") }
                }
            }
            OutlinedTextField(q, { q = it }, label = { Text("App search") })
            LazyColumn {
                items(apps.filter { it.second.contains(q, true) }, key = { it.first }) { a ->
                    val m = s.mins(a.first)
                    val o = s.opens(a.first)
                    ListItem(
                        headlineContent = { Text(a.second) },
                        supportingContent = { Text(
                            "Time: ${s.usedSec(a.first) / 60}/${if (m < 0) "-" else "${m + s.bonus(a.first)}"} min, " +
                            "Open: ${s.opened(a.first)}/${if (o < 0) "-" else "$o"}") },
                        trailingContent = { TextButton({ edit = a }) { Text("Limit") } }
                    )
                }
            }
        }
    }

    edit?.let { a ->
        val oldM = s.mins(a.first)
        val oldO = s.opens(a.first)
        var m by remember { mutableStateOf(if (oldM < 0) "" else "$oldM") }
        var o by remember { mutableStateOf(if (oldO < 0) "" else "$oldO") }
        AlertDialog(
            onDismissRequest = { edit = null },
            title = { Text(a.second) },
            text = { Column {
                OutlinedTextField(m, { m = it.filter(Char::isDigit).take(4) },
                    label = { Text("Roz kitne minute (khali = no limit)") })
                OutlinedTextField(o, { o = it.filter(Char::isDigit).take(4) },
                    label = { Text("Roz kitni baar open") })
                if (oldM >= 0) TextButton({
                    if (s.int("coins") >= 20) {
                        s.put("coins", s.int("coins")
                            - 20)
                        s.addBonus(a.first, 10)
                        edit = null; version++
                    }
                }) { Text("20 coins = +10 min (coins: ${s.int("coins")})") }
            } },
            confirmButton = { TextButton({
                val nm = m.toIntOrNull() ?: -1
                val no = o.toIntOrNull() ?: -1
                val save = { s.setLimit(a.first, nm, no); edit = null; version++ }
                val looser = (oldM >= 0 && (nm < 0 || nm > oldM)) ||
                    (oldO >= 0 && (no < 0 || no > oldO))
                if (looser) { edit = null; guard(save) } else save()
            }) { Text("Save") } }
        )
    }
}

@Composable
fun SitesTab(s: Store, guard: (() -> Unit) -> Unit) {
    var words by remember { mutableStateOf(s.set("words")) }
    var shorts by remember { mutableStateOf(s.int("shorts") == 1) }
    var t by remember { mutableStateOf("") }
    fun save(w: Set<String>) { words = w; s.put("words", w) }

    Column {
        Row {
            Text("YouTube Shorts block", Modifier.weight(1f))
            Switch(shorts, { on ->
                val change = { shorts = on; s.put("shorts", if (on) 1 else 0) }
                if (on) change() else guard(change)
            })
        }
        OutlinedTextField(t, { t = it }, label = { Text("Site ya keyword") })
        Button({ save(words + t.trim().lowercase()); t = "" },
            enabled = t.isNotBlank()) { Text("Block") }
        LazyColumn {
            items(words.sorted()) { w ->
                ListItem(headlineContent = { Text(w) }, trailingContent = {
                    TextButton({ guard { save(words - w) } }) { Text("Hatao") }
                })
            }
        }
    }
}

@Composable
fun SyllabusTab(s: Store) {
    var subject by remember { mutableStateOf("Physics") }
    var done by remember { mutableStateOf(s.set("done")) }
    val chapters = syllabus.getValue(subject)

    Column {
        ScrollableTabRow(syllabus.keys.indexOf(subject)) {
            syllabus.keys.forEach { k ->
                Tab(k == subject, { subject = k }, text = { Text(k) })
            }
        }
        Text("${chapters.count { "$subject/$it" in done }}/${chapters.size} complete")
        LazyColumn {
            items(chapters) { c ->
                val id = "$subject/$c"
                Row {
                    Checkbox(id in done, { on ->
                        done = if (on) done + id else done - id
                        s.put("done", done)
                        // Har chapter ka reward sirf ek baar
                        if (on && id !in s.set("paid")) {
                            s.put("paid", s.set("paid") + id)
                            s.put("coins", s.int("coins") + 10)
                        }
                    })
                    Text(c, Modifier.padding(top = 12.dp))
                }
            }
        }
    }
}

@Composable
fun TodoTab(s: Store) {
    var todos by remember { mutableStateOf(s.set("todos")) }
    var t by remember { mutableStateOf("") }
    fun save(x: Set<String>) { todos = x; s.put("todos", x) }

    Column {
        OutlinedTextField(t, { t = it }, label = { Text("Naya kaam") })
        Button({ save(todos + t.trim()); t = "" },
            enabled = t.isNotBlank()) { Text("Add") }
        LazyColumn {
            items(todos.sorted()) { x ->
                ListItem(headlineContent = { Text(x) }, trailingContent = {
                    TextButton({ save(todos - x) }) { Text("Ho gaya") }
                })
            }
        }
    }
}
