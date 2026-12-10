package com.autovideocontroller.automation

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AutomationEngine(private val executor: ActionExecutor, private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(AutomationState.IDLE)
    val state: StateFlow<AutomationState> = _state
    private var job: Job? = null
    private var permit = CompletableDeferred<Unit>()
    fun start(actions: List<AutomationAction>, onProgress: (Int, String) -> Unit) {
        check(job?.isActive != true) { "A session is already active." }; permit.complete(Unit)
        job = scope.launch {
            _state.value = AutomationState.RUNNING
            try { actions.forEachIndexed { index, action ->
                permit.await(); _state.value = AutomationState.RUNNING
                var result: Result<Unit>? = null
                repeat(action.meta.retries + 1) { if (result?.isSuccess != true) result = executor.execute(action) }
                result!!.getOrThrow(); onProgress(index + 1, "Completed ${index + 1} of ${actions.size}")
            }; _state.value = AutomationState.COMPLETED
            } catch (cancelled: CancellationException) { _state.value = AutomationState.STOPPED
            } catch (failure: Throwable) { _state.value = AutomationState.WAITING_FOR_USER; onProgress(-1, failure.message ?: "Action requires manual help") }
        }
    }
    fun pause() { if (_state.value == AutomationState.RUNNING) { permit = CompletableDeferred(); _state.value = AutomationState.PAUSED } }
    fun resume() { if (_state.value == AutomationState.PAUSED || _state.value == AutomationState.WAITING_FOR_USER) { permit.complete(Unit); _state.value = AutomationState.RUNNING } }
    fun stop() { job?.cancel(); job = null; _state.value = AutomationState.STOPPED }
}
