package com.autovideocontroller.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class GestureController(private val service: AccessibilityService) {
    suspend fun stroke(x1: Float, y1: Float, x2: Float = x1, y2: Float = y1, duration: Long = 80): Boolean = suspendCancellableCoroutine { cont ->
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val gesture = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, duration)).build()
        service.dispatchGesture(gesture, object : AccessibilityService.GestureResultCallback() { override fun onCompleted(g: GestureDescription?) { if (cont.isActive) cont.resume(true) }; override fun onCancelled(g: GestureDescription?) { if (cont.isActive) cont.resume(false) } }, null)
    }
}
