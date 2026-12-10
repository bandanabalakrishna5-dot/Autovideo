package com.autovideocontroller.model

import android.net.Uri
import com.autovideocontroller.automation.AutomationState

/** Intentionally contains no persistent fields; it exists only for this process session. */
data class AutomationSession(
    val document: ComparisonDocument? = null,
    val selectedIcons: List<Uri> = emptyList(),
    val pixelLabSteps: List<com.autovideocontroller.automation.AutomationAction> = emptyList(),
    val inShotSteps: List<com.autovideocontroller.automation.AutomationAction> = emptyList(),
    val state: AutomationState = AutomationState.IDLE,
    val progress: Int = 0,
    val message: String = "Ready"
)
