package com.autovideocontroller.automation

data class ActionMeta(val expectedPackage: String, val timeoutMs: Long = 8_000, val retries: Int = 1, val expectedText: String? = null)
sealed interface AutomationAction { val meta: ActionMeta
    data class Launch(val packageName: String, override val meta: ActionMeta = ActionMeta(packageName)): AutomationAction
    data class Click(val viewId: String? = null, val text: String? = null, override val meta: ActionMeta): AutomationAction
    data class Tap(val x: Float, val y: Float, override val meta: ActionMeta): AutomationAction
    data class LongPress(val x: Float, val y: Float, override val meta: ActionMeta): AutomationAction
    data class Swipe(val fromX: Float, val fromY: Float, val toX: Float, val toY: Float, override val meta: ActionMeta): AutomationAction
    data class EnterText(val text: String, val viewId: String? = null, override val meta: ActionMeta): AutomationAction
    data class Back(override val meta: ActionMeta): AutomationAction
    data class WaitFor(val text: String, override val meta: ActionMeta): AutomationAction
    data class Confirm(val prompt: String, override val meta: ActionMeta): AutomationAction
}
