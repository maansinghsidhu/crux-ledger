package com.northfield.cruxledger.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.northfield.cruxledger.domain.model.HangPhase
import com.northfield.cruxledger.domain.model.HangTimerState
import com.northfield.cruxledger.ui.theme.TabularTimerClockStyle

@Composable
fun HangTimerArcCanvas(
    timerState: HangTimerState,
    phaseLabel: String,
    modifier: Modifier = Modifier,
) {
    val totalPhaseSeconds = when (timerState.phase) {
        HangPhase.IDLE -> timerState.protocol.prepSeconds.coerceAtLeast(1)
        HangPhase.PREP -> timerState.protocol.prepSeconds.coerceAtLeast(1)
        HangPhase.HANG -> timerState.protocol.hangSeconds.coerceAtLeast(1)
        HangPhase.REST -> timerState.protocol.restSeconds.coerceAtLeast(1)
        HangPhase.SET_REST -> timerState.protocol.setRestSeconds.coerceAtLeast(1)
        HangPhase.COMPLETED -> 1
    }

    val rawProgress = when (timerState.phase) {
        HangPhase.IDLE -> 1f
        HangPhase.COMPLETED -> 0f
        else -> (timerState.secondsRemaining.toFloat() / totalPhaseSeconds.toFloat()).coerceIn(0f, 1f)
    }
    val animatedSweep by animateFloatAsState(
        targetValue = rawProgress * 360f,
        animationSpec = tween(durationMillis = 280),
        label = "timerSweep",
    )

    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val activeColor = when (timerState.phase) {
        HangPhase.HANG -> MaterialTheme.colorScheme.primaryContainer
        HangPhase.REST, HangPhase.SET_REST -> MaterialTheme.colorScheme.secondary
        HangPhase.PREP -> MaterialTheme.colorScheme.primary
        HangPhase.IDLE, HangPhase.COMPLETED -> MaterialTheme.colorScheme.outline
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(220.dp)
            .testTag("hang_timer_arc"),
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val strokePx = 14.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawArc(
                color = activeColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = phaseLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("timer_phase_label"),
            )
            Text(
                text = "${timerState.secondsRemaining}s",
                style = TabularTimerClockStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("timer_seconds_text"),
            )
        }
    }
}
