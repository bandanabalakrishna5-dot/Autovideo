package com.autovideocontroller.inshot

import com.autovideocontroller.automation.*

object InShotWorkflow {
    const val PACKAGE = "com.camerasideas.instashot"
    fun build(calibration: InShotCalibration) = buildList {
        add(AutomationAction.Launch(PACKAGE)); addAll(calibration.createProject); addAll(calibration.importImages); addAll(calibration.ratio)
        addAll(calibration.scrolling); addAll(calibration.music); addAll(calibration.export)
        add(AutomationAction.Confirm("Wait for the InShot export to finish and verify the result.", ActionMeta(PACKAGE, timeoutMs = 120_000)))
    }
}
