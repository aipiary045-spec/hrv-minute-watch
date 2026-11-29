package com.hrvminute.watch.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.hrvminute.watch.Screen
import com.hrvminute.watch.domain.HrvCalculator
import com.hrvminute.watch.domain.HrvOutcome

@Composable
fun ResultScreen(
    result: Screen.Result,
    onDone: () -> Unit,
    onTryAgain: () -> Unit,
) {
    Scaffold(timeText = { TimeText() }) {
        when (val outcome = result.outcome) {
            is HrvOutcome.Success -> SuccessContent(outcome = outcome, onDone = onDone)
            is HrvOutcome.PoorQuality -> PoorQualityContent(
                outcome = outcome,
                onDone = onDone,
                onTryAgain = onTryAgain,
            )
        }
    }
}

@Composable
private fun SuccessContent(outcome: HrvOutcome.Success, onDone: () -> Unit) {
    val metrics = outcome.metrics
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "RMSSD",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = formatMs(metrics.rmssdMs),
                style = MaterialTheme.typography.display1,
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = "ms",
                style = MaterialTheme.typography.title3,
                modifier = Modifier.padding(bottom = 5.dp),
            )
        }

        Spacer(Modifier.height(2.dp))

        Text(
            text = "SDNN ${formatMs(metrics.sdnnMs)} ms  ·  ${formatBpm(metrics.meanBpm)} bpm",
            style = MaterialTheme.typography.body2,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = "Higher usually means better recovered. Compare with your own trend.",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(10.dp))

        Button(onClick = onDone, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Done")
        }
    }
}

@Composable
private fun PoorQualityContent(
    outcome: HrvOutcome.PoorQuality,
    onDone: () -> Unit,
    onTryAgain: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Poor quality",
            style = MaterialTheme.typography.title2,
            color = MaterialTheme.colors.error,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Only ${outcome.validBeats} clean beats out of the " +
                "${HrvCalculator.MIN_VALID_BEATS} needed. No number is shown rather than a wrong one.",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        Button(onClick = onTryAgain, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Try again")
        }
        Spacer(Modifier.height(6.dp))
        CompactChip(onClick = onDone, label = { Text(text = "Close") })
    }
}
