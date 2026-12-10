package com.autovideocontroller.automation

interface ActionExecutor { suspend fun execute(action: AutomationAction): Result<Unit> }
