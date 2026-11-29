package com.hrvminute.watch

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hrvminute.watch.data.Reading
import com.hrvminute.watch.data.ReadingStore
import com.hrvminute.watch.domain.HrvCalculator
import com.hrvminute.watch.domain.HrvOutcome
import com.hrvminute.watch.sensor.HeartRateRecorder
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.ceil

const val RECORD_SECONDS = 60

sealed interface Screen {
    data object Home : Screen
    data object Recording : Screen
    data object History : Screen
    data class Result(val outcome: HrvOutcome, val reading: Reading?) : Screen
}

enum class RecordPhase { CONNECTING, RECORDING, FAILED }

data class RecordState(
    val phase: RecordPhase = RecordPhase.CONNECTING,
    val secondsLeft: Int = RECORD_SECONDS,
    val progress: Float = 0f,
    val liveBpm: Int? = null,
    val beats: Int = 0,
    val error: String? = null,
)

class HrvViewModel(
    context: Context,
    private val store: ReadingStore,
) : ViewModel() {

    private val appContext = context.applicationContext

    val readings: StateFlow<List<Reading>> = store.readings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _screen = MutableStateFlow<Screen>(Screen.Home)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    private val _record = MutableStateFlow(RecordState())
    val record: StateFlow<RecordState> = _record.asStateFlow()

    private var recorder: HeartRateRecorder? = null
    private var countdownJob: Job? = null

    private val sensorListener = object : HeartRateRecorder.Listener {
        override fun onReady() {
            startCountdown()
        }

        override fun onData(newIntervals: Int, pulse: Int?) {
            _record.update {
                it.copy(beats = it.beats + newIntervals, liveBpm = pulse ?: it.liveBpm)
            }
        }

        override fun onFailure(reason: String) {
            countdownJob?.cancel()
            stopSensor()
            _record.update { it.copy(phase = RecordPhase.FAILED, error = reason) }
        }
    }

    fun startReading() {
        if (recorder != null) return
        countdownJob?.cancel()
        _record.value = RecordState(phase = RecordPhase.CONNECTING)
        _screen.value = Screen.Recording
        val newRecorder = HeartRateRecorder(appContext, sensorListener)
        recorder = newRecorder
        newRecorder.start()
    }

    fun onBodySensorsDenied() {
        _screen.value = Screen.Recording
        _record.value = RecordState(
            phase = RecordPhase.FAILED,
            error = "Body sensors permission is needed to read your pulse. " +
                "Allow it for HRV Minute in the watch's app permissions and try again.",
        )
    }

    fun cancelReading() {
        countdownJob?.cancel()
        stopSensor()
        _record.value = RecordState()
        _screen.value = Screen.Home
    }

    fun openHistory() {
        _screen.value = Screen.History
    }

    fun deleteReading(id: Long) {
        viewModelScope.launch { store.delete(id) }
    }

    fun back() {
        when (_screen.value) {
            Screen.Home -> Unit
            Screen.Recording -> cancelReading()
            Screen.History -> _screen.value = Screen.Home
            is Screen.Result -> {
                _record.value = RecordState()
                _screen.value = Screen.Home
            }
        }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            val startMs = System.currentTimeMillis()
            val totalMs = RECORD_SECONDS * 1000.0
            while (isActive) {
                val elapsedMs = System.currentTimeMillis() - startMs
                val fraction = (elapsedMs / totalMs).coerceIn(0.0, 1.0).toFloat()
                val secondsLeft = ceil((totalMs - elapsedMs) / 1000.0).toInt().coerceAtLeast(0)
                _record.update {
                    it.copy(
                        phase = RecordPhase.RECORDING,
                        progress = fraction,
                        secondsLeft = secondsLeft,
                    )
                }
                if (fraction >= 1f) break
                delay(100)
            }
            finishReading()
        }
    }

    private fun finishReading() {
        val finished = recorder ?: return
        val intervals = finished.collectedIntervals()
        stopSensor()

        val outcome = HrvCalculator.calculate(intervals)
        val saved = if (outcome is HrvOutcome.Success) {
            val now = System.currentTimeMillis()
            Reading(
                id = now,
                takenAtEpochMs = now,
                rmssdMs = outcome.metrics.rmssdMs,
                sdnnMs = outcome.metrics.sdnnMs,
                meanBpm = outcome.metrics.meanBpm,
                validBeats = outcome.metrics.validBeats,
                durationSeconds = RECORD_SECONDS,
            ).also { reading ->
                viewModelScope.launch { store.add(reading) }
            }
        } else {
            null
        }

        _record.value = RecordState()
        _screen.value = Screen.Result(outcome = outcome, reading = saved)
    }

    private fun stopSensor() {
        recorder?.stop()
        recorder = null
    }

    override fun onCleared() {
        countdownJob?.cancel()
        stopSensor()
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return viewModelFactory {
                initializer { HrvViewModel(appContext, ReadingStore(appContext)) }
            }
        }
    }
}
