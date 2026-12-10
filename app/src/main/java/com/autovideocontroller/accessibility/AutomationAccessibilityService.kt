package com.autovideocontroller.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import com.autovideocontroller.automation.*
import com.autovideocontroller.security.ApplicationAllowlist
import kotlinx.coroutines.*

class AutomationAccessibilityService : AccessibilityService(), ActionExecutor {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var gestures: GestureController
    override fun onServiceConnected() { gestures = GestureController(this); instance = this }
    override fun onDestroy() { instance = null; serviceScope.cancel(); super.onDestroy() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    override suspend fun execute(action: AutomationAction): Result<Unit> = runCatching {
        val foreground = rootInActiveWindow?.packageName?.toString()
        if (action !is AutomationAction.Launch && foreground != action.meta.expectedPackage) error("Paused: expected ${action.meta.expectedPackage}, found ${foreground ?: "no active window"}.")
        if (action !is AutomationAction.Launch && !ApplicationAllowlist.isAllowed(foreground)) error("Paused: this screen is not approved for automation.")
        when (action) {
            is AutomationAction.Launch -> {
                if (!ApplicationAllowlist.isTarget(action.packageName)) error("Blocked launch of unapproved app.")
                packageManager.getLaunchIntentForPackage(action.packageName)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)?.let(::startActivity) ?: error("Target app is not installed.")
            }
            is AutomationAction.Click -> NodeFinder.find(rootInActiveWindow, action.viewId, action.text)?.let { node ->
                generateSequence(node) { it.parent }.firstOrNull { it.isClickable }?.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_CLICK) ?: error("Control is not clickable")
            } ?: error("Control not found. Calibrate it or complete this step manually.")
            is AutomationAction.EnterText -> NodeFinder.find(rootInActiveWindow, action.viewId, null)?.performAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_SET_TEXT, Bundle().apply { putCharSequence(android.view.accessibility.AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, action.text) }) ?: error("Editable layer not found.")
            is AutomationAction.Tap -> if (!gestures.stroke(action.x, action.y)) error("Tap failed")
            is AutomationAction.LongPress -> if (!gestures.stroke(action.x, action.y, duration = 700)) error("Long press failed")
            is AutomationAction.Swipe -> if (!gestures.stroke(action.fromX, action.fromY, action.toX, action.toY, 400)) error("Swipe failed")
            is AutomationAction.Back -> if (!performGlobalAction(GLOBAL_ACTION_BACK)) error("Back navigation failed")
            is AutomationAction.WaitFor -> withTimeout(action.meta.timeoutMs) { while (NodeFinder.find(rootInActiveWindow, null, action.text) == null) delay(150) }
            is AutomationAction.Confirm -> error("Manual confirmation needed: ${action.prompt}")
        }
        action.meta.expectedText?.let { wanted -> withTimeout(action.meta.timeoutMs) { while (NodeFinder.find(rootInActiveWindow, null, wanted) == null) delay(150) } }
    }
    companion object { @Volatile var instance: AutomationAccessibilityService? = null }
}
