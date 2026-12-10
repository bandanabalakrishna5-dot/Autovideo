package com.autovideocontroller.automation

import com.autovideocontroller.model.AutomationSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object SessionManager {
    private val mutable = MutableStateFlow(AutomationSession())
    val session: StateFlow<AutomationSession> = mutable
    fun update(transform: (AutomationSession) -> AutomationSession) { mutable.value = transform(mutable.value) }
    fun clear(reason: String = "Session cleared") { mutable.value = AutomationSession(message = reason) }
}
