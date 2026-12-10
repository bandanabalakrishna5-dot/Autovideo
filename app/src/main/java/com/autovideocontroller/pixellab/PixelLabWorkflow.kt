package com.autovideocontroller.pixellab

import com.autovideocontroller.automation.*
import com.autovideocontroller.model.ComparisonDocument

object PixelLabWorkflow {
    const val PACKAGE = "com.imaginstudio.imagetools.pixellab"
    /** Calibration uses placeholders. The user demonstrates selectors/gestures for their exact template. */
    fun build(document: ComparisonDocument, calibration: PixelLabCalibration): List<AutomationAction> = buildList {
        add(AutomationAction.Launch(PACKAGE)); addAll(calibration.openTemplate)
        document.items.chunked(4).forEachIndexed { page, group ->
            group.forEach { item ->
                addAll(calibration.heading.map { replaceText(it, document.heading) }); addAll(calibration.value.map { replaceText(it, item.value) })
                addAll(calibration.unit.map { replaceText(it, item.unit) }); addAll(calibration.title.map { replaceText(it, item.title) }); addAll(calibration.icon)
            }
            addAll(calibration.export); add(AutomationAction.Confirm("Verify PixelLab image ${page + 1} exported; do not overwrite the master template.", ActionMeta(PACKAGE)))
        }
    }
    private fun replaceText(action: AutomationAction, text: String) = if (action is AutomationAction.EnterText) action.copy(text = text) else action
}
