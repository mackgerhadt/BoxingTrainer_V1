package com.boxingtrainer.app.timer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boxingtrainer.app.data.Technique
import com.boxingtrainer.app.data.Techniques
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Phase { IDLE, GET_READY, ROUND, REST, DONE }

enum class Sound { BELL_START, BELL_END, WARNING, TICK }

data class Preset(val name: String, val rounds: Int, val roundSec: Int, val restSec: Int)

data class TimerState(
    val rounds: Int = 3,
    val roundSec: Int = 180,
    val restSec: Int = 60,
    val phase: Phase = Phase.IDLE,
    val currentRound: Int = 0,
    val remaining: Int = 0,
    val total: Int = 0,
    val running: Boolean = false,
    val combo: Technique? = null
)

class TimerViewModel : ViewModel() {

    companion object {
        const val READY_SECONDS = 10
        const val WARNING_AT = 10

        val presets = listOf(
            Preset("Beginner 3×2", 3, 120, 60),
            Preset("Amateur 3×3", 3, 180, 60),
            Preset("Pro 12×3", 12, 180, 60),
            Preset("HIIT 8×30s", 8, 30, 15)
        )
    }

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private val _sounds = MutableSharedFlow<Sound>(extraBufferCapacity = 8)
    val sounds: SharedFlow<Sound> = _sounds.asSharedFlow()

    private var job: Job? = null

    // ---------- Settings (only while idle) ----------

    private fun editable() = _state.value.phase == Phase.IDLE

    fun setRounds(n: Int) {
        if (editable()) _state.update { it.copy(rounds = n.coerceIn(1, 30)) }
    }

    fun setRoundSec(s: Int) {
        if (editable()) _state.update { it.copy(roundSec = s.coerceIn(15, 600)) }
    }

    fun setRestSec(s: Int) {
        if (editable()) _state.update { it.copy(restSec = s.coerceIn(0, 300)) }
    }

    fun applyPreset(p: Preset) {
        if (editable()) {
            _state.update { it.copy(rounds = p.rounds, roundSec = p.roundSec, restSec = p.restSec) }
        }
    }

    // ---------- Controls ----------

    fun start() {
        val s = _state.value
        if (s.phase != Phase.IDLE) return
        _state.update {
            it.copy(
                phase = Phase.GET_READY,
                currentRound = 1,
                remaining = READY_SECONDS,
                total = READY_SECONDS,
                running = true,
                combo = pickCombo()
            )
        }
        launchLoop()
    }

    fun pause() {
        job?.cancel()
        _state.update { it.copy(running = false) }
    }

    fun resume() {
        val s = _state.value
        if (s.running || s.phase == Phase.IDLE || s.phase == Phase.DONE) return
        _state.update { it.copy(running = true) }
        launchLoop()
    }

    fun toggle() {
        if (_state.value.running) pause() else resume()
    }

    fun reset() {
        job?.cancel()
        _state.update {
            it.copy(
                phase = Phase.IDLE,
                currentRound = 0,
                remaining = 0,
                total = 0,
                running = false,
                combo = null
            )
        }
    }

    fun skip() {
        val s = _state.value
        if (s.phase == Phase.IDLE || s.phase == Phase.DONE) return
        advance(s, silent = true)
    }

    // ---------- Engine ----------

    private fun launchLoop() {
        job?.cancel()
        job = viewModelScope.launch {
            while (true) {
                delay(1000)
                val s = _state.value
                if (!s.running) break
                val next = s.remaining - 1
                if (next > 0) {
                    _state.update { it.copy(remaining = next) }
                    if (s.phase == Phase.ROUND && next == WARNING_AT && s.roundSec > 20) {
                        _sounds.tryEmit(Sound.WARNING)
                    } else if (s.phase != Phase.ROUND && next <= 3) {
                        _sounds.tryEmit(Sound.TICK)
                    }
                } else {
                    advance(s, silent = false)
                }
                if (_state.value.phase == Phase.DONE) break
            }
        }
    }

    private fun advance(s: TimerState, silent: Boolean) {
        fun emit(sound: Sound) {
            if (!silent) _sounds.tryEmit(sound)
        }

        when (s.phase) {
            Phase.GET_READY -> {
                enterRound(s.currentRound, newCombo = s.combo)
                emit(Sound.BELL_START)
            }

            Phase.ROUND -> {
                if (s.currentRound >= s.rounds) {
                    job?.cancel()
                    _state.update {
                        it.copy(phase = Phase.DONE, remaining = 0, running = false, combo = null)
                    }
                    emit(Sound.BELL_END)
                } else if (s.restSec > 0) {
                    _state.update {
                        it.copy(
                            phase = Phase.REST,
                            remaining = s.restSec,
                            total = s.restSec,
                            combo = pickCombo()
                        )
                    }
                    emit(Sound.BELL_END)
                } else {
                    enterRound(s.currentRound + 1, newCombo = pickCombo())
                    emit(Sound.BELL_START)
                }
            }

            Phase.REST -> {
                enterRound(s.currentRound + 1, newCombo = s.combo)
                emit(Sound.BELL_START)
            }

            else -> Unit
        }
    }

    private fun enterRound(round: Int, newCombo: Technique?) {
        _state.update {
            it.copy(
                phase = Phase.ROUND,
                currentRound = round,
                remaining = it.roundSec,
                total = it.roundSec,
                combo = newCombo
            )
        }
    }

    private fun pickCombo(): Technique = Techniques.combos.random()

    override fun onCleared() {
        job?.cancel()
        super.onCleared()
    }
}
