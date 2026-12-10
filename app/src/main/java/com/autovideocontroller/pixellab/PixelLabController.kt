package com.autovideocontroller.pixellab

import com.autovideocontroller.model.ComparisonDocument

class PixelLabController { fun plan(document: ComparisonDocument, calibration: PixelLabCalibration) = PixelLabWorkflow.build(document, calibration) }
