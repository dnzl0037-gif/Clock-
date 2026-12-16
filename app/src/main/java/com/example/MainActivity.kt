package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.ClockTab
import com.example.ui.ClockEffect
import com.example.ui.ClockViewModel
import com.example.ui.components.AddCitySheet
import com.example.ui.components.ClockSettingsSheet
import com.example.ui.components.TimerAlarmHelper
import com.example.ui.screens.ClockScreen
import com.example.ui.screens.StopwatchScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.screens.ZenClockOverlay
import com.example.ui.theme.SimplyClockTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimplyClockApp()
        }
    }
}

@Composable
fun SimplyClockApp(viewModel: ClockViewModel = viewModel()) {
    val context = LocalContext.current
    val alarmHelper = remember(context) { TimerAlarmHelper(context.applicationContext) }

    DisposableEffect(alarmHelper) {
        onDispose { alarmHelper.stopAlarm() }
    }

    LaunchedEffect(viewModel, alarmHelper) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ClockEffect.TimerCompleted -> alarmHelper.startAlarm()
                ClockEffect.StopTimerAlarm -> alarmHelper.stopAlarm()
            }
        }
    }

    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val isZenMode by viewModel.isZenMode.collectAsStateWithLifecycle()
    val isSettingsOpen by viewModel.isSettingsOpen.collectAsStateWithLifecycle()
    val isAddCityOpen by viewModel.isAddCityOpen.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val worldCities by viewModel.worldCities.collectAsStateWithLifecycle()
    val stopwatchState by viewModel.stopwatch.collectAsStateWithLifecycle()
    val timerState by viewModel.timer.collectAsStateWithLifecycle()

    SimplyClockTheme(themeMode = preferences.themeMode) {
        // Return to Clock tab when pressing system back on Stopwatch/Timer
        BackHandler(enabled = !isZenMode && activeTab != ClockTab.CLOCK) {
            viewModel.selectTab(ClockTab.CLOCK)
        }

        val tabs = listOf(
            ClockTabItem(
                tab = ClockTab.CLOCK,
                label = stringResource(R.string.tab_clock),
                selectedIcon = Icons.Filled.Schedule,
                unselectedIcon = Icons.Outlined.Schedule
            ),
            ClockTabItem(
                tab = ClockTab.STOPWATCH,
                label = stringResource(R.string.tab_stopwatch),
                selectedIcon = Icons.Filled.Timer,
                unselectedIcon = Icons.Outlined.Timer
            ),
            ClockTabItem(
                tab = ClockTab.TIMER,
                label = stringResource(R.string.tab_timer),
                selectedIcon = Icons.Filled.HourglassBottom,
                unselectedIcon = Icons.Outlined.HourglassEmpty
            )
        )

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 680.dp

                if (useNavRail) {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                tabs.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                    )
                                }
                            }

                            TabContentHost(
                                activeTab = activeTab,
                                nowMillis = nowMillis,
                                preferences = preferences,
                                worldCities = worldCities,
                                stopwatchState = stopwatchState,
                                timerState = timerState,
                                viewModel = viewModel,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                } else {
                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                tabs.forEach { item ->
                                    val selected = activeTab == item.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(item.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                contentDescription = item.label
                                            )
                                        },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        TabContentHost(
                            activeTab = activeTab,
                            nowMillis = nowMillis,
                            preferences = preferences,
                            worldCities = worldCities,
                            stopwatchState = stopwatchState,
                            timerState = timerState,
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isZenMode,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ZenClockOverlay(
                    nowMillis = nowMillis,
                    preferences = preferences,
                    onExit = { viewModel.toggleZenMode(false) }
                )
            }

            if (isSettingsOpen) {
                ClockSettingsSheet(
                    preferences = preferences,
                    onToggle24Hour = viewModel::toggle24Hour,
                    onSetShowSeconds = viewModel::setShowSeconds,
                    onSetSmoothSweep = viewModel::setSmoothSecondHand,
                    onSetThemeMode = viewModel::setThemeMode,
                    onDismiss = { viewModel.setSettingsOpen(false) }
                )
            }

            if (isAddCityOpen) {
                AddCitySheet(
                    savedZoneIds = preferences.savedZoneIds,
                    nowMillis = nowMillis,
                    is24Hour = preferences.is24Hour,
                    onAddCity = viewModel::addWorldCity,
                    onDismiss = { viewModel.setAddCityOpen(false) }
                )
            }
        }
    }
}

@Composable
private fun TabContentHost(
    activeTab: ClockTab,
    nowMillis: Long,
    preferences: com.example.data.ClockPreferences,
    worldCities: List<com.example.model.WorldCityDisplay>,
    stopwatchState: com.example.model.StopwatchUiState,
    timerState: com.example.model.TimerUiState,
    viewModel: ClockViewModel,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = activeTab,
        label = "clock_tab_crossfade",
        modifier = modifier
    ) { tab ->
        when (tab) {
            ClockTab.CLOCK -> ClockScreen(
                nowMillis = nowMillis,
                preferences = preferences,
                worldCities = worldCities,
                onToggle24Hour = viewModel::toggle24Hour,
                onOpenSettings = { viewModel.setSettingsOpen(true) },
                onEnterZenMode = { viewModel.toggleZenMode(true) },
                onOpenAddCity = { viewModel.setAddCityOpen(true) },
                onRemoveCity = viewModel::removeWorldCity
            )
            ClockTab.STOPWATCH -> StopwatchScreen(
                state = stopwatchState,
                onToggleRun = viewModel::toggleStopwatch,
                onLap = viewModel::recordLap,
                onReset = viewModel::resetStopwatch
            )
            ClockTab.TIMER -> TimerScreen(
                state = timerState,
                onAdjustInput = viewModel::adjustTimerInput,
                onSelectPreset = viewModel::selectTimerPreset,
                onStartOrResume = viewModel::startOrResumeTimer,
                onPause = viewModel::pauseTimer,
                onAddMinute = viewModel::addOneMinuteToTimer,
                onReset = viewModel::resetTimer,
                onRestartCompleted = viewModel::restartCompletedTimer
            )
        }
    }
}

private data class ClockTabItem(
    val tab: ClockTab,
    val label: String,
    val selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    val unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector
)
