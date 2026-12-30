package com.sobhan.lexigate

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.content.Intent

class GateKeeperService : AccessibilityService() {
    private var lastPackage = ""
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == lastPackage) return
        lastPackage = pkg
        val prefs = getSharedPreferences("lexigate_settings", MODE_PRIVATE)
        val selected = prefs.getStringSet("targets", emptySet()) ?: emptySet()
        if (!selected.contains(pkg)) return
        val cooldown = prefs.getLong("cooldown_ms", 15 * 60 * 1000L)
        val key = "unlock_${pkg}"
        val until = prefs.getLong(key, 0L)
        if (System.currentTimeMillis() < until) return
        val intent = Intent(this, QuizOverlayActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            .putExtra("target_package", pkg)
        startActivity(intent)
    }
    override fun onInterrupt() {}
}
