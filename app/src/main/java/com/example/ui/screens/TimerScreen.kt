package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockFormatter
import com.example.model.TimerUiState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun TimerScreen(
    state: TimerUiState,
    onAdjustInput: (hoursDelta: Int, minutesDelta: Int, secondsDelta: Int) -> Unit,
    onSelectPreset: (minutes: Int) -> Unit,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onAddMinute: () -> Unit,
    onReset: () -> Unit,
    onRestartCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tab_timer),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (!state.isStarted) {
                TimerSetupView(
                    state = state,
                    onAdjustInput = onAdjustInput,
                    onSelectPreset = onSelectPreset,
                    onStart = onStartOrResume
                )
            } else {
                TimerRunningView(
                    state = state,
                    onPause = onPause,
                    onResume = onStartOrResume,
                    onAddMinute = onAddMinute,
                    onReset = onReset,
                    onRestartCompleted = onRestartCompleted
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TimerSetupView(
    state: TimerUiState,
    onAdjustInput: (Int, Int, Int) -> Unit,
    onSelectPreset: (Int) -> Unit,
    onStart: () -> Unit
) {
    val presets = listOf(1, 3, 5, 10, 15, 30)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DurationStepperColumn(
                    label = stringResource(R.string.timer_hours_label),
                    value = state.inputHours,
                    onIncrement = { onAdjustInput(1, 0, 0) },
                    onDecrement = { onAdjustInput(-1, 0, 0) },
                    testTagPrefix = "timer_hours"
                )
                Text(
                    text = ":",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 18.dp)
                )
                DurationStepperColumn(
                    label = stringResource(R.string.timer_minutes_label),
                    value = state.inputMinutes,
                    onIncrement = { onAdjustInput(0, 1, 0) },
                    onDecrement = { onAdjustInput(0, -1, 0) },
                    testTagPrefix = "timer_minutes"
                )
                Text(
                    text = ":",
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 18.dp)
                )
                DurationStepperColumn(
                    label = stringResource(R.string.timer_seconds_label),
                    value = state.inputSeconds,
                    onIncrement = { onAdjustInput(0, 0, 5) },
                    onDecrement = { onAdjustInput(0, 0, -5) },
                    testTagPrefix = "timer_seconds"
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(22.dp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = stringResource(R.string.timer_presets_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { mins ->
                val isSelected = state.inputHours == 0 &&
                    state.inputMinutes == mins &&
                    state.inputSeconds == 0
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPreset(mins) },
                    label = {
                        Text(
                            text = "${mins}m",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("timer_preset_${mins}m")
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(28.dp))

    Button(
        onClick = onStart,
        enabled = state.totalDurationMillis > 0L,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(56.dp)
            .fillMaxWidth()
            .testTag("timer_start_button"),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.timer_start),
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun DurationStepperColumn(
    label: String,
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    testTagPrefix: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        IconButton(
            onClick = onIncrement,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("${testTagPrefix}_plus")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.increase_value, label),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = "%02d".format(value),
            style = MaterialTheme.typography.displayMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = MaterialTheme.colorScheme.onSurface
        )

        IconButton(
            onClick = onDecrement,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("${testTagPrefix}_minus")
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = stringResource(R.string.decrease_value, label),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TimerRunningView(
    state: TimerUiState,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onAddMinute: () -> Unit,
    onReset: () -> Unit,
    onRestartCompleted: () -> Unit
) {
    val progress = if (state.totalDurationMillis > 0L) {
        (state.remainingMillis.toFloat() / state.totalDurationMillis.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val infiniteTransition = rememberInfiniteTransition(label = "timer_done_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val activeColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = if (state.isCompleted) activeColor.copy(alpha = pulseAlpha) else trackColor,
                radius = radius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            if (!state.isCompleted && progress > 0f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.isCompleted) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = stringResource(R.string.timer_done_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.timer_done_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val formatted = ClockFormatter.formatCountdown(state.remainingMillis)
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = if (formatted.length > 5) 38.sp else 48.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.testTag("timer_countdown_display")
                )

                if (state.endsAtLabel != null) {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = stringResource(R.string.timer_ends_at, state.endsAtLabel),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(28.dp))

    if (state.isCompleted) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onRestartCompleted,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(54.dp)
                    .testTag("timer_restart_button"),
                contentPadding = PaddingValues(horizontal = 22.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.timer_restart))
            }

            Button(
                onClick = onReset,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(54.dp)
                    .testTag("timer_dismiss_button"),
                contentPadding = PaddingValues(horizontal = 26.dp)
            ) {
                Icon(imageVector = Icons.Outlined.NotificationsOff, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.timer_dismiss))
            }
        }
    } else {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(52.dp)
                    .testTag("timer_cancel_button"),
                contentPadding = PaddingValues(horizontal = 18.dp)
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.timer_cancel))
            }

            Button(
                onClick = if (state.isRunning) onPause else onResume,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(56.dp)
                    .testTag("timer_pause_resume_button"),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (state.isRunning) {
                        stringResource(R.string.timer_pause)
                    } else {
                        stringResource(R.string.timer_resume)
                    }
                )
            }

            FilledTonalButton(
                onClick = onAddMinute,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(52.dp)
                    .testTag("timer_add_minute_button"),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.timer_add_minute),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = SpaceGroteskFontFamily
                    )
                )
            }
        }
    }
}
