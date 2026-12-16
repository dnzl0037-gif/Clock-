package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClockPreferences
import com.example.model.ClockFormatter
import com.example.ui.components.AnalogClockDial
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun ZenClockOverlay(
    nowMillis: Long,
    preferences: ClockPreferences,
    onExit: () -> Unit
) {
    BackHandler(onBack = onExit)

    val (mainTime, secondsText, amPm) = ClockFormatter.formatDigitalClock(
        nowMillis = nowMillis,
        is24Hour = preferences.is24Hour
    )
    val dateHeader = ClockFormatter.formatDateHeader(nowMillis)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp)
    ) {
        IconButton(
            onClick = onExit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .minimumInteractiveComponentSize()
                .testTag("exit_zen_mode_button")
        ) {
            Icon(
                imageVector = Icons.Default.FullscreenExit,
                contentDescription = stringResource(R.string.action_exit_zen_mode),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight
            val dialSize = (minOf(maxWidth, maxHeight) * 0.62f).coerceIn(180.dp, 320.dp)

            if (isLandscape) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(40.dp)
                ) {
                    Box(modifier = Modifier.size(dialSize)) {
                        AnalogClockDial(
                            nowMillis = nowMillis,
                            showSeconds = preferences.showSeconds,
                            smoothSweep = preferences.smoothSecondHand
                        )
                    }
                    ZenDigitalReadout(
                        mainTime = mainTime,
                        secondsText = secondsText,
                        amPm = amPm,
                        dateHeader = dateHeader,
                        showSeconds = preferences.showSeconds
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(dialSize)) {
                        AnalogClockDial(
                            nowMillis = nowMillis,
                            showSeconds = preferences.showSeconds,
                            smoothSweep = preferences.smoothSecondHand
                        )
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    ZenDigitalReadout(
                        mainTime = mainTime,
                        secondsText = secondsText,
                        amPm = amPm,
                        dateHeader = dateHeader,
                        showSeconds = preferences.showSeconds
                    )
                }
            }
        }
    }
}

@Composable
private fun ZenDigitalReadout(
    mainTime: String,
    secondsText: String,
    amPm: String?,
    dateHeader: String,
    showSeconds: Boolean
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = mainTime,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 68.sp,
                    lineHeight = 72.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onBackground
            )
            if (showSeconds || amPm != null) {
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.padding(bottom = 12.dp)) {
                    if (showSeconds) {
                        Text(
                            text = secondsText,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontFeatureSettings = "tnum"
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (amPm != null) {
                        Text(
                            text = amPm.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = dateHeader,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
