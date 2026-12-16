package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.R
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogClockDial(
    nowMillis: Long,
    showSeconds: Boolean,
    smoothSweep: Boolean,
    modifier: Modifier = Modifier
) {
    val dialDescription = stringResource(R.string.cd_analog_clock)
    val surfaceColor = MaterialTheme.colorScheme.surface
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val outlineColor = MaterialTheme.colorScheme.outline
    val primaryInk = MaterialTheme.colorScheme.onSurface
    val secondaryInk = MaterialTheme.colorScheme.onSurfaceVariant
    val accentOrange = MaterialTheme.colorScheme.primary

    val calendar = remember { Calendar.getInstance(TimeZone.getDefault()) }
    calendar.timeInMillis = nowMillis

    val millis = calendar.get(Calendar.MILLISECOND)
    val seconds = calendar.get(Calendar.SECOND)
    val minutes = calendar.get(Calendar.MINUTE)
    val hours = calendar.get(Calendar.HOUR)

    val effectiveSeconds = if (smoothSweep) {
        seconds + millis / 1000f
    } else {
        seconds.toFloat()
    }
    val effectiveMinutes = minutes + effectiveSeconds / 60f
    val effectiveHours = (hours % 12) + effectiveMinutes / 60f

    val secondAngle = effectiveSeconds * 6f
    val minuteAngle = effectiveMinutes * 6f
    val hourAngle = effectiveHours * 30f

    val numeralPaint = remember(secondaryInk) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryInk.toArgb()
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .semantics { contentDescription = dialDescription }
    ) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        // Dial plate with subtle radial depth
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(surfaceColor, surfaceVariant.copy(alpha = 0.55f)),
                center = center,
                radius = radius
            ),
            radius = radius * 0.96f,
            center = center
        )

        // Outer precision bezel
        drawCircle(
            color = outlineColor.copy(alpha = 0.65f),
            radius = radius * 0.96f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = radius * 0.015f)
        )

        // Subtle inner chapter ring
        drawCircle(
            color = outlineColor.copy(alpha = 0.25f),
            radius = radius * 0.80f,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = radius * 0.006f)
        )

        // 60 precision tick marks
        for (i in 0 until 60) {
            val angleRad = Math.toRadians((i * 6.0) - 90.0)
            val isHourMark = i % 5 == 0
            val outerR = radius * 0.90f
            val innerR = if (isHourMark) radius * 0.80f else radius * 0.86f
            val strokeW = if (isHourMark) radius * 0.022f else radius * 0.009f
            val tickColor = if (isHourMark) primaryInk else secondaryInk.copy(alpha = 0.45f)

            val start = Offset(
                x = center.x + (innerR * cos(angleRad)).toFloat(),
                y = center.y + (innerR * sin(angleRad)).toFloat()
            )
            val end = Offset(
                x = center.x + (outerR * cos(angleRad)).toFloat(),
                y = center.y + (outerR * sin(angleRad)).toFloat()
            )
            drawLine(
                color = tickColor,
                start = start,
                end = end,
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        // Cardinal numerals (12, 3, 6, 9)
        numeralPaint.textSize = radius * 0.125f
        val numeralRadius = radius * 0.68f
        val fontMetrics = numeralPaint.fontMetrics
        val verticalOffset = -(fontMetrics.ascent + fontMetrics.descent) / 2f

        val cardinals = listOf(
            "12" to -90.0,
            "3" to 0.0,
            "6" to 90.0,
            "9" to 180.0
        )
        cardinals.forEach { (label, deg) ->
            val rad = Math.toRadians(deg)
            val x = center.x + (numeralRadius * cos(rad)).toFloat()
            val y = center.y + (numeralRadius * sin(rad)).toFloat() + verticalOffset
            drawContext.canvas.nativeCanvas.drawText(label, x, y, numeralPaint)
        }

        // Hour hand
        drawClockHand(
            center = center,
            angleDegrees = hourAngle,
            length = radius * 0.50f,
            tailLength = radius * 0.10f,
            strokeWidth = radius * 0.044f,
            color = primaryInk
        )

        // Minute hand
        drawClockHand(
            center = center,
            angleDegrees = minuteAngle,
            length = radius * 0.74f,
            tailLength = radius * 0.12f,
            strokeWidth = radius * 0.028f,
            color = primaryInk
        )

        // Center pinion under second hand
        drawCircle(
            color = primaryInk,
            radius = radius * 0.045f,
            center = center
        )

        // Signature International Orange Second Hand
        if (showSeconds) {
            drawClockHand(
                center = center,
                angleDegrees = secondAngle,
                length = radius * 0.83f,
                tailLength = radius * 0.19f,
                strokeWidth = radius * 0.013f,
                color = accentOrange
            )
            drawCircle(
                color = accentOrange,
                radius = radius * 0.030f,
                center = center
            )
            drawCircle(
                color = surfaceColor,
                radius = radius * 0.012f,
                center = center
            )
        } else {
            drawCircle(
                color = accentOrange,
                radius = radius * 0.022f,
                center = center
            )
        }
    }
}

private fun DrawScope.drawClockHand(
    center: Offset,
    angleDegrees: Float,
    length: Float,
    tailLength: Float,
    strokeWidth: Float,
    color: Color
) {
    val rad = (angleDegrees - 90.0) * (PI / 180.0)
    val cosA = cos(rad).toFloat()
    val sinA = sin(rad).toFloat()

    val start = Offset(
        x = center.x - tailLength * cosA,
        y = center.y - tailLength * sinA
    )
    val end = Offset(
        x = center.x + length * cosA,
        y = center.y + length * sinA
    )

    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
}
