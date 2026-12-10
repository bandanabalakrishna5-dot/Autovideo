package com.autovideocontroller

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.autovideocontroller.accessibility.AutomationAccessibilityService
import com.autovideocontroller.automation.*
import com.autovideocontroller.importer.*
import com.autovideocontroller.model.*
import com.autovideocontroller.pixellab.*
import com.autovideocontroller.inshot.*
import com.autovideocontroller.security.PermissionManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var engine: AutomationEngine? = null
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Dashboard(
            accessibilityEnabled = PermissionManager.isAccessibilityEnabled(this),
            onOpenAccessibility = { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
            onRun = { actions -> runPlan(actions) },
            onPause = { engine?.pause(); SessionManager.update { it.copy(state = AutomationState.PAUSED, message = "Paused") } },
            onResume = { engine?.resume(); SessionManager.update { it.copy(state = AutomationState.RUNNING, message = "Resumed") } },
            onStop = { engine?.stop(); SessionManager.clear("Stopped and cleared") }
        ) } }
    }
    private fun runPlan(actions: List<AutomationAction>) {
        val service = AutomationAccessibilityService.instance ?: run { SessionManager.update { it.copy(state = AutomationState.FAILED, message = "Enable Auto Video Controller in Accessibility settings first.") }; return }
        engine = AutomationEngine(service, lifecycleScope)
        engine!!.start(actions) { current, message -> SessionManager.update { it.copy(state = engine!!.state.value, progress = current, message = message) } }
    }
    override fun onStop() { super.onStop(); if (isFinishing) { engine?.stop(); SessionManager.clear("Closed and cleared") } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun Dashboard(accessibilityEnabled: Boolean, onOpenAccessibility: () -> Unit, onRun: (List<AutomationAction>) -> Unit, onPause: () -> Unit, onResume: () -> Unit, onStop: () -> Unit) {
    val session by SessionManager.session.collectAsState(); var source by remember { mutableStateOf("") }; var parseError by remember { mutableStateOf<String?>(null) }
    var screen by remember { mutableStateOf("dashboard") }
    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        // OpenMultipleDocuments is already constrained to image/png; content URIs
        // commonly do not expose their filename in the URI string.
        // The picker is launched with the image/png MIME filter, so retain its
        // returned content URIs directly (their filenames are not reliable).
        val icons = uris
        SessionManager.update { old -> old.copy(selectedIcons = icons, document = old.document?.let { d -> d.copy(items = ImageMatcher.match(d.items, icons)) }, message = "Selected ${icons.size} PNG icons") }
    }
    if (screen == "calibration") { CalibrationScreen(onBack = { screen = "dashboard" }); return }
    Scaffold(topBar = { TopAppBar(title = { Text("Auto Video Controller") }) }) { padding -> LazyColumn(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Offline, session-only automation for your own PixelLab and InShot workflow.", style = MaterialTheme.typography.bodyMedium) }
        item { AssistChip(onClick = onOpenAccessibility, label = { Text(if (accessibilityEnabled) "Accessibility enabled" else "Enable accessibility") }) }
        item { OutlinedTextField(source, { source = it }, Modifier.fillMaxWidth().height(180.dp), label = { Text("Paste JSON, CSV, or structured CSV-style text") }) }
        item { Button(onClick = { try { val trimmed = source.trim(); val doc = if (trimmed.startsWith("{") || trimmed.startsWith("[")) JsonParser.parse(trimmed) else CsvParser.parse(trimmed); SessionManager.update { it.copy(document = doc, state = AutomationState.READY, message = "Imported ${doc.items.size} records") }; parseError = null } catch (e: Exception) { parseError = e.message } }, modifier = Modifier.fillMaxWidth()) { Text("Import comparison data", maxLines = 1) }; parseError?.let { Text(it, color = MaterialTheme.colorScheme.error) } }
        item { OutlinedButton(onClick = { iconPicker.launch(arrayOf("image/png")) }, modifier = Modifier.fillMaxWidth()) { Text("Select PNG icons", maxLines = 1) } }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { screen = "calibration" }, modifier = Modifier.fillMaxWidth()) { Text("Configure automation", maxLines = 1) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onPause, modifier = Modifier.weight(1f)) { Text("Pause", maxLines = 1) }
                    OutlinedButton(onClick = onResume, modifier = Modifier.weight(1f)) { Text("Resume", maxLines = 1) }
                }
                OutlinedButton(onClick = onStop, modifier = Modifier.fillMaxWidth()) { Text("Emergency stop & clear", maxLines = 1) }
            }
        }
        item { Text("Status: ${session.message}") }
        session.document?.let { doc ->
            item { Text("Preview — ${doc.heading}", style = MaterialTheme.typography.titleMedium) }
            items(doc.items) { item -> Text("${item.title}: ${item.value} ${item.unit}${if (item.imageUri == null) "  • icon missing" else ""}") }
            item { Button(enabled = accessibilityEnabled && doc.items.all { it.imageUri != null }, onClick = {
                // Empty calibration intentionally produces no unsafe clicks; configure actions before real use.
                val textSteps = session.pixelLabSteps.filterIsInstance<AutomationAction.EnterText>()
                val controls = session.pixelLabSteps.filterNot { it is AutomationAction.EnterText }
                val pixel = PixelLabCalibration(openTemplate = controls, heading = textSteps.take(1), value = textSteps.drop(1).take(1), unit = textSteps.drop(2).take(1), title = textSteps.drop(3).take(1))
                val inshot = InShotCalibration(createProject = session.inShotSteps)
                val plan = PixelLabController().plan(doc, pixel) + InShotController().plan(inshot)
                onRun(plan)
            }, modifier = Modifier.fillMaxWidth()) { Text("Start automation", maxLines = 1) } }
            item { Text("Before starting, configure PixelLab and InShot actions. The controller never overwrites a template or bypasses paid features.", style = MaterialTheme.typography.bodySmall) }
        }
    } }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun CalibrationScreen(onBack: () -> Unit) {
    var target by remember { mutableStateOf("PixelLab") }; var mode by remember { mutableStateOf("Click") }
    var control by remember { mutableStateOf("") }; var x by remember { mutableStateOf("") }; var y by remember { mutableStateOf("") }
    val packageName = if (target == "PixelLab") PixelLabWorkflow.PACKAGE else InShotWorkflow.PACKAGE
    Scaffold(topBar = { TopAppBar(title = { Text("Guided calibration") }, navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }) }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Calibration is session-only. First open the target app and identify one safe control at a time. Accessible text/IDs are preferred; use coordinates only as a fallback.")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip(target == "PixelLab", { target = "PixelLab" }, { Text("PixelLab") }); FilterChip(target == "InShot", { target = "InShot" }, { Text("InShot") }) }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip(mode == "Click", { mode = "Click" }, { Text("Click text") }); FilterChip(mode == "Text", { mode = "Text" }, { Text("Text layer") }); FilterChip(mode == "Tap", { mode = "Tap" }, { Text("Tap point") }) }
            if (mode == "Tap") { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(x, { x = it }, label = { Text("X") }, modifier = Modifier.weight(1f)); OutlinedTextField(y, { y = it }, label = { Text("Y") }, modifier = Modifier.weight(1f)) } } else OutlinedTextField(control, { control = it }, label = { Text(if (mode == "Text") "Editable view ID (recommended)" else "Visible control text or view ID") }, modifier = Modifier.fillMaxWidth())
            Button(onClick = {
                if (mode != "Tap" && control.isBlank()) return@Button
                val meta = ActionMeta(packageName)
                val action = when (mode) { "Tap" -> AutomationAction.Tap(x.toFloatOrNull() ?: return@Button, y.toFloatOrNull() ?: return@Button, meta); "Text" -> AutomationAction.EnterText("CALIBRATION", control.ifBlank { null }, meta); else -> AutomationAction.Click(if (control.contains('/')) control else null, if (control.contains('/')) null else control, meta) }
                SessionManager.update { old -> if (target == "PixelLab") old.copy(pixelLabSteps = old.pixelLabSteps + action, message = "Added PixelLab calibration step") else old.copy(inShotSteps = old.inShotSteps + action, message = "Added InShot calibration step") }
                control = ""; x = ""; y = ""
            }, modifier = Modifier.fillMaxWidth()) { Text("Add calibrated step", maxLines = 1) }
            Text("Added PixelLab steps: ${SessionManager.session.value.pixelLabSteps.size}; InShot steps: ${SessionManager.session.value.inShotSteps.size}")
            Text("PixelLab: add template-opening clicks, then editable layers. InShot: add project/import/ratio/effect/music/export controls in order. Text-layer steps receive heading/value/unit/title values during PixelLab batches.")
            Text("If a control is not accessible, use a coordinate action only after you verify it on your phone. Ads, purchase dialogs, passwords, OTPs and unexpected apps are always blocked.")
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("I understand", maxLines = 1) }
        }
    }
}
