package com.luna.core.audiodsp

import com.luna.core.dsp.core.ParametricEQ
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the user's audio-effect state and pushes the composed EQ into the playback processor.
 * The UI observes [state]; the playback layer owns [processor] and inserts it into the renderer.
 */
class DspController(
    val processor: ParametricEqProcessor = ParametricEqProcessor(),
) {
    data class State(
        val baseEq: ParametricEQ = ParametricEQ.FLAT,
        val bassBoostDb: Double = 0.0,
        val enabled: Boolean = true,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    /** Called after every user change (not after [restore]). The app uses it to persist the state. */
    @Volatile
    var onChange: ((State) -> Unit)? = null

    private var userChanged = false

    fun setBaseEq(eq: ParametricEQ) = update { it.copy(baseEq = eq) }

    fun setBassBoostDb(db: Double) = update { it.copy(bassBoostDb = db.coerceIn(0.0, EqComposer.BASS_MAX_DB)) }

    /** Bypass toggle: disabled means a flat EQ is pushed; the user's settings are kept. */
    fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }

    /**
     * Applies a state saved earlier. It does not call [onChange], so restoring does not write back. It is
     * ignored once the user has changed something, so a late restore cannot undo a newer choice.
     */
    fun restore(saved: State) {
        if (userChanged) return
        _state.value = saved
        processor.submit(effective(saved))
    }

    private fun update(transform: (State) -> State) {
        userChanged = true
        val next = transform(_state.value)
        _state.value = next
        processor.submit(effective(next))
        onChange?.invoke(next)
    }

    internal fun effective(state: State): ParametricEQ =
        if (!state.enabled) ParametricEQ.FLAT
        else EqComposer.compose(state.baseEq, state.bassBoostDb)
}
