package com.autovideocontroller.inshot

import com.autovideocontroller.automation.AutomationAction
data class InShotCalibration(val createProject: List<AutomationAction> = emptyList(), val importImages: List<AutomationAction> = emptyList(), val ratio: List<AutomationAction> = emptyList(), val scrolling: List<AutomationAction> = emptyList(), val music: List<AutomationAction> = emptyList(), val export: List<AutomationAction> = emptyList())
