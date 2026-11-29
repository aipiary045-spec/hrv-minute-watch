package com.hrvminute.watch.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.hrvminute.watch.data.Reading

@Composable
fun HistoryScreen(
    readings: List<Reading>,
    onDelete: (Long) -> Unit,
) {
    val listState = rememberScalingLazyListState()
    Scaffold(
        timeText = { TimeText() },
        positionIndicator = {
            if (listState.centerItemIndex > 0) PositionIndicator(listState)
        },
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 26.dp, bottom = 14.dp, start = 10.dp, end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "title") {
                Text(text = "History", style = MaterialTheme.typography.title2)
            }

            if (readings.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = "No readings yet",
                        style = MaterialTheme.typography.body2,
                        color = MaterialTheme.colors.secondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (readings.size >= 2) {
                item(key = "sparkline") {
                    val oldestFirst = readings.reversed()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "RMSSD · last ${oldestFirst.size}",
                            style = MaterialTheme.typography.caption1,
                            color = MaterialTheme.colors.secondary,
                        )
                        Spacer(Modifier.height(4.dp))
                        RmssdSparkline(
                            values = oldestFirst.map { it.rmssdMs.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .padding(horizontal = 12.dp),
                        )
                    }
                }
            }

            readings.forEach { reading ->
                item(key = reading.id) {
                    ReadingRow(reading = reading, onDelete = { onDelete(reading.id) })
                }
            }
        }
    }
}

@Composable
private fun ReadingRow(reading: Reading, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colors.surface)
            .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatMs(reading.rmssdMs),
                    style = MaterialTheme.typography.title2,
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = "ms",
                    style = MaterialTheme.typography.caption1,
                    modifier = Modifier.padding(bottom = 3.dp),
                )
            }
            Text(
                text = "${formatBpm(reading.meanBpm)} bpm · ${formatTakenAt(reading.takenAtEpochMs)}",
                style = MaterialTheme.typography.caption1,
                color = MaterialTheme.colors.secondary,
            )
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .clickable(onClick = onDelete)
                .semantics { contentDescription = "Delete reading" },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "✕",
                style = MaterialTheme.typography.title3,
                color = MaterialTheme.colors.secondary,
            )
        }
    }
}
