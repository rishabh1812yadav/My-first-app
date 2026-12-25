package com.study.lock

import android.content.Context
import java.security.MessageDigest
import java.time.LocalDate

class Store(c: Context) {
    private val p = c.getSharedPreferences("lock", Context.MODE_PRIVATE)
    private fun day() = LocalDate.now().toString()

    fun int(k: String, d: Int = 0) = p.getInt(k, d)
    fun put(k: String, v: Int) = p.edit().putInt(k, v).apply()
    fun set(k: String): Set<String> = p.getStringSet(k, emptySet())!!.toSet()
    fun put(k: String, v: Set<String>) = p.edit().putStringSet(k, v).apply()

    // -1 = koi limit nahi
    fun mins(a: String) = int("min_$a", -1)
    fun opens(a: String) = int("open_$a", -1)
    fun setLimit(a: String, m: Int, o: Int) { put("min_$a", m); put("open_$a", o) }
    fun usedSec(a: String) = int("used_${day()}_$a")
    fun addSec(a: String) = put("used_${day()}_$a", usedSec(a) + 1)
    fun opened(a: String) = int("cnt_${day()}_$a")
    fun addOpen(a: String) = put("cnt_${day()}_$a", opened(a) + 1)
    fun bonus(a: String) = int("bonus_${day()}_$a")
    fun addBonus(a: String, m: Int) = put("bonus_${day()}_$a", bonus(a) + m)

    var focusUntil: Long
        get() = p.getLong("focus", 0)
        set(v) = p.edit().putLong("focus", v).apply()

    private fun hash(s: String) = MessageDigest.getInstance("SHA-256")
        .digest(s.toByteArray()).joinToString("") { "%02x".format(it) }
    fun hasPass() = p.contains("pass")
    fun setPass(s: String) = p.edit().putString("pass", hash(s)).apply()
    fun checkPass(s: String) = p.getString("pass", null) == hash(s)

    fun blockReason(a: String): String? = when {
        mins(a) < 0 && opens(a) < 0 -> null
        System.currentTimeMillis() < focusUntil -> "Focus chal raha hai"
        mins(a) >= 0 && usedSec(a) >= (mins(a) + bonus(a)) * 60 -> "Aaj ka time khatm"
        opens(a) >= 0 && opened(a) > opens(a) -> "Open limit khatm"
        else -> null
    }
}
