package com.shanaya.assistant

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class ScreenService : AccessibilityService() {

    private var lastShown = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val now = System.currentTimeMillis()
        if (now - lastShown < 3000) return
        val root = rootInActiveWindow ?: return
        val words = mutableListOf<String>()
        collect(root, words)
        if (words.isEmpty()) return
        lastShown = now
        Toast.makeText(this, words.joinToString(" | ").take(200), Toast.LENGTH_LONG).show()
    }

    private fun collect(node: AccessibilityNodeInfo, words: MutableList<String>) {
        if (node.isPassword || words.size >= 20) return
        val text = node.text ?: node.contentDescription
        if (!text.isNullOrBlank()) words.add(text.toString())
        for (i in 0 until node.childCount) {
            node.getChild(i)?.let { collect(it, words) }
        }
    }

    override fun onInterrupt() {}
}
