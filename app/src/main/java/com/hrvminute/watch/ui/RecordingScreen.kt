package com.hrvminute.watch.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.hrvminute.watch.RecordPhase
import com.hrvminute.watch.RecordState

@Composable
fun RecordingScreen(state: RecordState, onCancel: () -> Unit) {
    // The countdown has to stay readable for the whole minute.
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    Scaffold(timeText = { TimeText() }) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.phase == RecordPhase.FAILED) {
                FailureContent(state.error.orEmpty(), onCancel)
            } else {
                CapturingContent(state)
                CompactChip(
                    onClick = onCancel,
                    label = { Text(text = "Cancel") },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun CapturingContent(state: RecordState) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(modifier = Modifier.size(140.dp), contentAlignment = Alignment.Center) {
            ProgressRing(
                progress = state.progress,
                indeterminate = state.phase == RecordPhase.CONNECTING,
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (state.phase == RecordPhase.CONNECTING) {
                    Text(text = "Sensor", style = MaterialTheme.typography.title3)
                    Text(
                        text = "connecting",
                        style = MaterialTheme.typography.caption1,
                        color = MaterialTheme.colors.secondary,
                    )
                } else {
                    Text(
                        text = state.secondsLeft.toString(),
                        style = MaterialTheme.typography.display1,
                    )
                    Text(
                        text = "seconds",
                        style = MaterialTheme.typography.caption1,
                        color = MaterialTheme.colors.secondary,
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = state.liveBpm?.let { "$it bpm" } ?: "— bpm",
            style = MaterialTheme.typography.title2,
        )
        Text(
            text = if (state.phase == RecordPhase.RECORDING) "${state.beats} beats" else "keep still",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary,
        )
    }
}

@Composable
private fun FailureContent(error: String, onCancel: () -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Can't start",
            style = MaterialTheme.typography.title3,
            color = MaterialTheme.colors.error,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = error,
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        CompactChip(onClick = onCancel, label = { Text(text = "Close") })
    }
}

@Composable
private fun ProgressRing(progress: Float, indeterminate: Boolean) {
    val trackColor = MaterialTheme.colors.onSurface.copy(alpha = 0.10f)
    val ringColor = MaterialTheme.colors.primary

    val transition = rememberInfiniteTransition(label = "ring")
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin",
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeWidth = 9.dp.toPx()
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val arcTopLeft = Offset(inset, inset)

        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        if (indeterminate) {
            drawArc(
                color = ringColor,
                startAngle = spin - 90f,
                sweepAngle = 80f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        } else {
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
    }
}
