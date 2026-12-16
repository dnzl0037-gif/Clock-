package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClockPreferences
import com.example.data.ClockPreferencesRepository
import com.example.model.ClockFormatter
import com.example.model.ClockTab
import com.example.model.StopwatchLap
import com.example.model.StopwatchUiState
import com.example.model.TimerUiState
import com.example.model.WORLD_CITY_CATALOG
import com.example.model.WorldCityDisplay
import com.example.model.WorldCitySpec
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

sealed interface ClockEffect {
    data object TimerCompleted : ClockEffect
    data object StopTimerAlarm : ClockEffect
}

class ClockViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ClockPreferencesRepository(application.applicationContext)

    val preferences: StateFlow<ClockPreferences> = repository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ClockPreferences()
        )

    private val _activeTab = MutableStateFlow(ClockTab.CLOCK)
    val activeTab: StateFlow<ClockTab> = _activeTab.asStateFlow()

    private val _isZenMode = MutableStateFlow(false)
    val isZenMode: StateFlow<Boolean> = _isZenMode.asStateFlow()

    private val _isSettingsOpen = MutableStateFlow(false)
    val isSettingsOpen: StateFlow<Boolean> = _isSettingsOpen.asStateFlow()

    private val _isAddCityOpen = MutableStateFlow(false)
    val isAddCityOpen: StateFlow<Boolean> = _isAddCityOpen.asStateFlow()

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    val worldCities: StateFlow<List<WorldCityDisplay>> = combine(
        _nowMillis,
        preferences
    ) { now, prefs ->
        prefs.savedZoneIds.mapNotNull { zoneId ->
            WORLD_CITY_CATALOG.firstOrNull { it.zoneId == zoneId }
        }.map { spec ->
            ClockFormatter.buildWorldCityDisplay(
                spec = spec,
                nowMillis = now,
                is24Hour = prefs.is24Hour
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    // Stopwatch state
    private val _stopwatch = MutableStateFlow(StopwatchUiState())
    val stopwatch: StateFlow<StopwatchUiState> = _stopwatch.asStateFlow()
    private var stopwatchAccumulatedMillis = 0L
    private var stopwatchStartRealtime = 0L
    private var stopwatchLastLapTotal = 0L
    private var stopwatchJob: Job? = null

    // Timer state
    private val _timer = MutableStateFlow(TimerUiState())
    val timer: StateFlow<TimerUiState> = _timer.asStateFlow()
    private var timerEndRealtime = 0L
    private var timerJob: Job? = null

    private val _effects = MutableSharedFlow<ClockEffect>(extraBufferCapacity = 4)
    val effects: SharedFlow<ClockEffect> = _effects.asSharedFlow()

    init {
        startClockTicker()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                _nowMillis.value = System.currentTimeMillis()
                val useFastFrame = preferences.value.smoothSecondHand &&
                    preferences.value.showSeconds &&
                    _activeTab.value == ClockTab.CLOCK
                delay(if (useFastFrame) 33L else 250L)
            }
        }
    }

    fun selectTab(tab: ClockTab) {
        _activeTab.value = tab
    }

    fun toggleZenMode(enabled: Boolean) {
        _isZenMode.value = enabled
    }

    fun setSettingsOpen(open: Boolean) {
        _isSettingsOpen.value = open
    }

    fun setAddCityOpen(open: Boolean) {
        _isAddCityOpen.value = open
    }

    fun toggle24Hour() {
        viewModelScope.launch {
            repository.setIs24Hour(!preferences.value.is24Hour)
        }
    }

    fun setShowSeconds(show: Boolean) {
        viewModelScope.launch {
            repository.setShowSeconds(show)
        }
    }

    fun setSmoothSecondHand(smooth: Boolean) {
        viewModelScope.launch {
            repository.setSmoothSecondHand(smooth)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun addWorldCity(spec: WorldCitySpec) {
        viewModelScope.launch {
            repository.addWorldZone(spec.zoneId)
            _isAddCityOpen.value = false
        }
    }

    fun removeWorldCity(zoneId: String) {
        viewModelScope.launch {
            repository.removeWorldZone(zoneId)
        }
    }

    // --- Stopwatch Actions ---

    fun toggleStopwatch() {
        val current = _stopwatch.value
        if (current.isRunning) {
            stopwatchAccumulatedMillis += SystemClock.elapsedRealtime() - stopwatchStartRealtime
            stopwatchJob?.cancel()
            stopwatchJob = null
            _stopwatch.update {
                it.copy(
                    elapsedMillis = stopwatchAccumulatedMillis,
                    isRunning = false
                )
            }
        } else {
            stopwatchStartRealtime = SystemClock.elapsedRealtime()
            _stopwatch.update { it.copy(isRunning = true) }
            stopwatchJob?.cancel()
            stopwatchJob = viewModelScope.launch {
                while (isActive) {
                    val elapsed = stopwatchAccumulatedMillis +
                        (SystemClock.elapsedRealtime() - stopwatchStartRealtime)
                    _stopwatch.update { it.copy(elapsedMillis = elapsed) }
                    delay(20L)
                }
            }
        }
    }

    fun recordLap() {
        val current = _stopwatch.value
        if (!current.isRunning && current.elapsedMillis == 0L) return

        val total = if (current.isRunning) {
            stopwatchAccumulatedMillis + (SystemClock.elapsedRealtime() - stopwatchStartRealtime)
        } else {
            current.elapsedMillis
        }
        val split = (total - stopwatchLastLapTotal).coerceAtLeast(0L)
        stopwatchLastLapTotal = total

        val newLap = StopwatchLap(
            lapNumber = current.laps.size + 1,
            splitMillis = split,
            totalMillis = total
        )
        val updatedLaps = listOf(newLap) + current.laps

        val fastest = if (updatedLaps.size >= 2) {
            updatedLaps.minByOrNull { it.splitMillis }?.lapNumber
        } else null
        val slowest = if (updatedLaps.size >= 2) {
            updatedLaps.maxByOrNull { it.splitMillis }?.lapNumber
        } else null

        _stopwatch.update {
            it.copy(
                elapsedMillis = total,
                laps = updatedLaps,
                fastestLapNumber = fastest,
                slowestLapNumber = slowest
            )
        }
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        stopwatchJob = null
        stopwatchAccumulatedMillis = 0L
        stopwatchStartRealtime = 0L
        stopwatchLastLapTotal = 0L
        _stopwatch.value = StopwatchUiState()
    }

    // --- Timer Actions ---

    fun adjustTimerInput(hoursDelta: Int = 0, minutesDelta: Int = 0, secondsDelta: Int = 0) {
        val current = _timer.value
        if (current.isStarted) return

        val newHours = (current.inputHours + hoursDelta).coerceIn(0, 23)
        val newMinutes = ((current.inputMinutes + minutesDelta + 60) % 60)
        val newSeconds = ((current.inputSeconds + secondsDelta + 60) % 60)

        val durationMillis = ((newHours * 3600L) + (newMinutes * 60L) + newSeconds) * 1000L
        _timer.update {
            it.copy(
                inputHours = newHours,
                inputMinutes = newMinutes,
                inputSeconds = newSeconds,
                totalDurationMillis = durationMillis,
                remainingMillis = durationMillis
            )
        }
    }

    fun selectTimerPreset(minutes: Int) {
        val current = _timer.value
        if (current.isStarted) return

        val hrs = minutes / 60
        val mins = minutes % 60
        val durationMillis = minutes * 60_000L
        _timer.update {
            it.copy(
                inputHours = hrs,
                inputMinutes = mins,
                inputSeconds = 0,
                totalDurationMillis = durationMillis,
                remainingMillis = durationMillis
            )
        }
    }

    fun startOrResumeTimer() {
        val current = _timer.value
        val targetMillis = if (current.isStarted) current.remainingMillis else current.totalDurationMillis
        if (targetMillis <= 0L) return

        timerEndRealtime = SystemClock.elapsedRealtime() + targetMillis
        val endsAtEpoch = System.currentTimeMillis() + targetMillis
        val endsAtText = ClockFormatter.formatEndsAt(endsAtEpoch, preferences.value.is24Hour)

        _timer.update {
            it.copy(
                remainingMillis = targetMillis,
                isRunning = true,
                isStarted = true,
                isCompleted = false,
                endsAtLabel = endsAtText
            )
        }

        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                val remaining = (timerEndRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                if (remaining == 0L) {
                    _timer.update {
                        it.copy(
                            remainingMillis = 0L,
                            isRunning = false,
                            isCompleted = true,
                            endsAtLabel = null
                        )
                    }
                    _effects.tryEmit(ClockEffect.TimerCompleted)
                    break
                } else {
                    _timer.update { it.copy(remainingMillis = remaining) }
                }
                delay(40L)
            }
        }
    }

    fun pauseTimer() {
        val current = _timer.value
        if (!current.isRunning) return
        timerJob?.cancel()
        timerJob = null
        val remaining = (timerEndRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _timer.update {
            it.copy(
                remainingMillis = remaining,
                isRunning = false,
                endsAtLabel = null
            )
        }
    }

    fun addOneMinuteToTimer() {
        val current = _timer.value
        if (!current.isStarted) return
        val extra = 60_000L
        if (current.isRunning) {
            timerEndRealtime += extra
            val remaining = (timerEndRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
            val endsAtEpoch = System.currentTimeMillis() + remaining
            val endsAtText = ClockFormatter.formatEndsAt(endsAtEpoch, preferences.value.is24Hour)
            _timer.update {
                it.copy(
                    totalDurationMillis = it.totalDurationMillis + extra,
                    remainingMillis = remaining,
                    endsAtLabel = endsAtText
                )
            }
        } else {
            _timer.update {
                it.copy(
                    totalDurationMillis = it.totalDurationMillis + extra,
                    remainingMillis = it.remainingMillis + extra
                )
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        timerJob = null
        _effects.tryEmit(ClockEffect.StopTimerAlarm)
        _timer.update {
            val baseMillis = ((it.inputHours * 3600L) + (it.inputMinutes * 60L) + it.inputSeconds) * 1000L
            it.copy(
                totalDurationMillis = baseMillis,
                remainingMillis = baseMillis,
                isRunning = false,
                isStarted = false,
                isCompleted = false,
                endsAtLabel = null
            )
        }
    }

    fun restartCompletedTimer() {
        _effects.tryEmit(ClockEffect.StopTimerAlarm)
        val current = _timer.value
        val baseMillis = ((current.inputHours * 3600L) + (current.inputMinutes * 60L) + current.inputSeconds) * 1000L
        _timer.update {
            it.copy(
                totalDurationMillis = baseMillis,
                remainingMillis = baseMillis,
                isStarted = false,
                isCompleted = false,
                isRunning = false
            )
        }
        startOrResumeTimer()
    }

    override fun onCleared() {
        super.onCleared()
        stopwatchJob?.cancel()
        timerJob?.cancel()
    }
}
