package com.study.lock

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppsTab(s: Store, apps: List<Pair<String, String>>, guard: (() -> Unit) -> Unit, openSettings: () -> Unit) {
    var version by remember { mutableIntStateOf(0) }
    var edit by remember { mutableStateOf<Pair<String, String>?>(null) }
    var q by remember { mutableStateOf("") }

    key(version) {
        LazyColumn {
            item {
                OutlinedButton(
                    onClick = openSettings,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.SettingsAccessibility, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Accessibility Service ON karo")
                }

                val left = (s.focusUntil - System.currentTimeMillis()) / 60000
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (left > 0) Color(0xFFFFF3E0) else Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            if (left > 0) "🔥 Focus Mode Active: $left min baaki" else "🎯 Focus Lock (Limit wale apps band)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        if (left <= 0) {
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(25, 50, 90).forEach { m ->
                                    FilledTonalButton({
                                        s.focusUntil = maxOf(s.focusUntil, System.currentTimeMillis() + m * 60000L)
                                        version++
                                    }, modifier = Modifier.weight(1f)) { Text("${m}m") }
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    q, { q = it }, label = { Text("App search karo...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    singleLine = true
                )
            }

            items(apps.filter { it.second.contains(q, true) }, key = { it.first }) { a ->
                val m = s.mins(a.first)
                val o = s.opens(a.first)
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    ListItem(
                        headlineContent = { Text(a.second, fontWeight = FontWeight.Medium) },
                        supportingContent = {
                            Text("⏱ ${s.usedSec(a.first) / 60}/${if (m < 0) "∞" else "${m + s.bonus(a.first)}"} min | 🚀 ${s.opened(a.first)}/${if (o < 0) "∞" else "$o"} baar")
                        },
                        trailingContent = {
                            FilledTonalIconButton({ edit = a }) { Icon(Icons.Default.Edit, "Limit") }
                        }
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
            icon = { Icon(Icons.Default.Apps, null) },
            title = { Text(a.second, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(m, { m = it.filter(Char::isDigit).take(4) },
                        label = { Text("Roz kitne minute (khali = no limit)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(o, { o = it.filter(Char::isDigit).take(4) },
                        label = { Text("Roz kitni baar open") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                    if (oldM >= 0) {
                        Spacer(Modifier.height(16.dp))
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))) {
                            Row(modifier = Modifier.padding(12.dp).clickable {
                                if (s.int("coins") >= 20) {
                                    s.put("coins", s.int("coins") - 20)
                                    s.addBonus(a.first, 10)
                                    edit = null; version++
                                }
                            }, verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MonetizationOn, null, tint = Color(0xFFF57F17))
                                Spacer(Modifier.width(8.dp))
                                Text("20 Coins dekar +10 min lo\n(Aapke paas: ${s.int("coins")} coins)", fontSize = 13.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton({
                    val nm = m.toIntOrNull() ?: -1
                    val no = o.toIntOrNull() ?: -1
                    val save = { s.setLimit(a.first, nm, no); edit = null; version++ }
                    val looser = (oldM >= 0 && (nm < 0 || nm > oldM)) || (oldO >= 0 && (no < 0 || no > oldO))
                    if (looser) { edit = null; guard(save) } else save()
                }) { Text("Save Limit") }
            },
            dismissButton = { TextButton({ edit = null }) { Text("Cancel") } }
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
        Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE4EC))) {
            ListItem(
                headlineContent = { Text("YouTube Shorts Block", fontWeight = FontWeight.Bold) },
                supportingContent = { Text("Reels/Shorts se bacho") },
                leadingContent = { Icon(Icons.Default.Block, null, tint = Color.Red) },
                trailingContent = { Switch(shorts, { on ->
                    val change = { shorts = on; s.put("shorts", if (on) 1 else 0) }
                    if (on) change() else guard(change)
                }) }
            )
        }

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(t, { t = it }, label = { Text("Site ya keyword daalo") }, modifier = Modifier.weight(1f), singleLine = true)
            Spacer(Modifier.width(8.dp))
            Button({ save(words + t.trim().lowercase()); t = "" }, enabled = t.isNotBlank(), modifier = Modifier.align(Alignment.CenterVertically)) { Text("Block") }
        }

        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(words.sorted()) { w ->
                ListItem(
                    headlineContent = { Text(w) },
                    leadingContent = { Icon(Icons.Default.LinkOff, null, tint = Color.Gray) },
                    trailingContent = {
                        IconButton({ guard { save(words - w) } }) { Icon(Icons.Default.Delete, "Hatao", tint = Color.Red) }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun SyllabusTab(s: Store) {
    var subject by remember { mutableStateOf("Physics") }
    var done by remember { mutableStateOf(s.set("done")) }
    val chapters = syllabus.getValue(subject)
    val completedCount = chapters.count { "$subject/$it" in done }

    Column {
        ScrollableTabRow(selectedTabIndex = syllabus.keys.indexOf(subject), edgePadding = 0.dp) {
            syllabus.keys.forEach { k ->
                Tab(k == subject, { subject = k }, text = { Text(k) })
            }
        }

        LinearProgressIndicator(
            progress = { if (chapters.isEmpty()) 0f else completedCount.toFloat() / chapters.size },
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).height(8.dp),
        )
        Text("$completedCount / ${chapters.size} Chapters Complete", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Har chapter complete karne par +10 Coins milenge! 🪙", fontSize = 12.sp, color = Color.Gray)

        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(chapters) { c ->
                val id = "$subject/$c"
                val isDone = id in done
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isDone) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Checkbox(isDone, { on ->
                            done = if (on) done + id else done - id
                            s.put("done", done)
                            if (on && id !in s.set("paid")) {
                                s.put("paid", s.set("paid") + id)
                                s.put("coins", s.int("coins") + 10)
                            }
                        })
                        Text(c, modifier = Modifier.padding(start = 8.dp))
                    }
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
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(t, { t = it }, label = { Text("Naya kaam likho...") }, modifier = Modifier.weight(1f), singleLine = true)
            Spacer(Modifier.width(8.dp))
            Button({ save(todos + t.trim()); t = "" }, enabled = t.isNotBlank(), modifier = Modifier.align(Alignment.CenterVertically)) { Text("Add") }
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(todos.sorted()) { x ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(x) },
                        leadingContent = { Icon(Icons.Default.TaskAlt, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            TextButton({ save(todos - x) }) { Text("Done ✓", color = Color(0xFF4CAF50)) }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CardsTab(s: Store) {
    var cards by remember { mutableStateOf(s.set("cards")) }
    var q by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    var open by remember { mutableStateOf("") }
    fun save(x: Set<String>) { cards = x; s.put("cards", x) }

    Column {
        OutlinedTextField(q, { q = it }, label = { Text("Sawaal (Question)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(a, { a = it }, label = { Text("Jawab (Answer)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        Button({ save(cards + "${q.trim()}\u001F${a.trim()}"); q = ""; a = "" },
            enabled = q.isNotBlank() && a.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Flashcard Add Karo") }

        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(cards.sorted()) { c ->
                val question = c.substringBefore('\u001F')
                val answer = c.substringAfter('\u001F')
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { open = if (open == c) "" else c },
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(question, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (open == c) {
                            Spacer(Modifier.height(8.dp))
                            Text(answer, color = MaterialTheme.colorScheme.primary, fontSize = 15.sp)
                        } else {
                            Spacer(Modifier.height(4.dp))
                            Text("Jawab dekhne ke liye tap karo", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(end = 8.dp, bottom = 8.dp), horizontalArrangement = Arrangement.End) {
                        TextButton({ save(cards - c) }) { Text("Delete", color = Color.Red) }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleTab(s: Store) {
    val c = LocalContext.current
    var list by remember { mutableStateOf(s.set("alarms")) }
    var t by remember { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }
    fun save(x: Set<String>) { list = x; s.put("alarms", x) }

    Column {
        OutlinedTextField(t, { t = it }, label = { Text("Kya padhna hai is waqt?") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        Button({ if (t.isNotBlank()) showPicker = true }, enabled = t.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.AlarmAdd, null)
            Spacer(Modifier.width(8.dp))
            Text("Time Chuno (Roz bajega)")
        }

        if (showPicker) {
            StudyTimePickerDialog(
                onDismiss = { showPicker = false },
                onConfirm = { h, m ->
                    val e = "%02d:%02d %s".format(h, m, t.trim())
                    save(list + e)
                    schedule(c, e)
                    t = ""
                    showPicker = false
                }
            )
        }

        Spacer(Modifier.height(16.dp))
        LazyColumn {
            items(list.sorted()) { e ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    ListItem(
                        headlineContent = { Text(e.substring(0, 5), fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                        supportingContent = { Text(e.substring(6)) },
                        leadingContent = { Icon(Icons.Default.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            IconButton({
                                c.getSystemService(android.app.AlarmManager::class.java).cancel(alarmIntent(c, e))
                                save(list - e)
                            }) { Icon(Icons.Default.Delete, "Hatao", tint = Color.Red) }
                        }
                    )
                }
            }
        }
    }
}
