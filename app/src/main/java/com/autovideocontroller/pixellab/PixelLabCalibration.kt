package com.autovideocontroller.pixellab

import com.autovideocontroller.automation.AutomationAction

/** Ephemeral calibration: actions are deliberately never written to disk. */
data class PixelLabCalibration(val openTemplate: List<AutomationAction> = emptyList(), val heading: List<AutomationAction> = emptyList(), val value: List<AutomationAction> = emptyList(), val unit: List<AutomationAction> = emptyList(), val title: List<AutomationAction> = emptyList(), val icon: List<AutomationAction> = emptyList(), val export: List<AutomationAction> = emptyList())
