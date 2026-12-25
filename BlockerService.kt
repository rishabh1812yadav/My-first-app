package com.study.lock

import android.accessibilityservice.AccessibilityService
import android.os.*
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class BlockerService : AccessibilityService() {
    private lateinit var s: Store
    private val h = Handler(Looper.getMainLooper())
    private var current = ""
    private val urlBars = mapOf(
        "com.android.chrome" to "com.android.chrome:id/url_bar",
        "com.brave.browser" to "com.brave.browser:id/url_bar"
    )
    private val tick = object : Runnable {
        override fun run() { check(); h.postDelayed(this, 1000) }
    }

    override fun onServiceConnected() {
        s = Store(this)
        h.removeCallbacks(tick)
        h.post(tick)
    }

    private fun check() {
        if (!getSystemService(PowerManager::class.java).isInteractive) return
        val root = rootInActiveWindow ?: return
        val app = root.packageName?.toString() ?: return
        if (app == "com.android.systemui") return
        val limited = s.mins(app) >= 0 || s.opens(app) >= 0
        if (app != current) {
            current = app
            if (limited && s.blockReason(app) == null) s.addOpen(app)
        }
        if (limited) {
            s.blockReason(app)?.let { block(it); return }
            s.addSec(app)
        }
        urlBars[app]?.let { id ->
            val url = root.findAccessibilityNodeInfosByViewId(id)
                .firstOrNull()?.text?.toString()?.lowercase() ?: ""
            if (s.set("words").any { it in url }) block("Site/keyword blocked")
        }
        if (app == "com.google.android.youtube" && s.int("shorts") == 1 &&
            root.findAccessibilityNodeInfosByViewId("$app:id/reel_recycler")
                .any { it.isVisibleToUser }) block("Shorts blocked")
    }

    private fun block(msg: String) {
        performGlobalAction(GLOBAL_ACTION_HOME)
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { h.removeCallbacks(tick); super.onDestroy() }
}
