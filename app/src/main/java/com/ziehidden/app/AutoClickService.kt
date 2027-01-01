package com.ziehidden.app

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoClickService : AccessibilityService() {

    // Ubah jadi true lewat tombol di MainActivity saat ingin bot mulai bekerja
    companion object {
        var isRunning = false
        val targetTexts = listOf("Force stop", "Paksa berhenti", "Uninstall", "Hapus instalan", "OK")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isRunning || event == null) return

        val rootNode = rootInActiveWindow ?: return
        for (text in targetTexts) {
            val nodes = rootNode.findAccessibilityNodeInfosByText(text)
            for (node in nodes) {
                if (clickNodeOrParent(node)) {
                    break
                }
            }
        }
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo?): Boolean {
        var current = node
        while (current != null) {
            if (current.isClickable && current.isEnabled) {
                current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                return true
            }
            current = current.parent
        }
        return false
    }

    override fun onInterrupt() {
        isRunning = false
    }
}
