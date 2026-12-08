package com.macha.core.audiodsp

import com.macha.core.dsp.core.ParametricEQ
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

    fun setBaseEq(eq: ParametricEQ) = update { it.copy(baseEq = eq) }

    fun setBassBoostDb(db: Double) = update { it.copy(bassBoostDb = db.coerceIn(0.0, EqComposer.BASS_MAX_DB)) }

    /** Bypass toggle: disabled means a flat EQ is pushed; the user's settings are kept. */
    fun setEnabled(enabled: Boolean) = update { it.copy(enabled = enabled) }

    private fun update(transform: (State) -> State) {
        val next = transform(_state.value)
        _state.value = next
        processor.submit(effective(next))
    }

    internal fun effective(state: State): ParametricEQ =
        if (!state.enabled) ParametricEQ.FLAT
        else EqComposer.compose(state.baseEq, state.bassBoostDb)
}
