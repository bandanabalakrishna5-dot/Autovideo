package com.autovideocontroller.accessibility

import android.view.accessibility.AccessibilityNodeInfo

object NodeFinder {
    fun find(root: AccessibilityNodeInfo?, viewId: String?, text: String?): AccessibilityNodeInfo? {
        root ?: return null
        viewId?.let { root.findAccessibilityNodeInfosByViewId(it).firstOrNull()?.let { node -> return node } }
        if (!text.isNullOrBlank()) return root.findAccessibilityNodeInfosByText(text).firstOrNull { it.isVisibleToUser }
        return null
    }
}
