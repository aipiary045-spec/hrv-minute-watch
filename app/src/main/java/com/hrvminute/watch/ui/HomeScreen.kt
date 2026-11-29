package com.hrvminute.watch.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.CompactChip
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import com.hrvminute.watch.data.Reading

@Composable
fun HomeScreen(
    last: Reading?,
    onNewReading: () -> Unit,
    onHistory: () -> Unit,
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
            contentPadding = PaddingValues(top = 26.dp, bottom = 14.dp, start = 14.dp, end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item(key = "title") {
                Text(text = "HRV", style = MaterialTheme.typography.title2)
            }

            item(key = "last") {
                if (last == null) {
                    EmptyReadingTile()
                } else {
                    LastReadingTile(last)
                }
            }

            item(key = "guidance") {
                Text(
                    text = "Sit still · wrist relaxed · band snug",
                    style = MaterialTheme.typography.caption1,
                    color = MaterialTheme.colors.secondary,
                    textAlign = TextAlign.Center,
                )
            }

            item(key = "start") {
                Button(onClick = onNewReading, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "New reading")
                }
            }

            item(key = "history") {
                CompactChip(onClick = onHistory, label = { Text(text = "History") })
            }
        }
    }
}

@Composable
private fun Tile(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colors.surface)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun LastReadingTile(reading: Reading) {
    Tile {
        Text(
            text = "LAST READING",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary,
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = formatMs(reading.rmssdMs), style = MaterialTheme.typography.display2)
            Spacer(Modifier.width(4.dp))
            Text(
                text = "ms",
                style = MaterialTheme.typography.body2,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Text(
            text = "${formatBpm(reading.meanBpm)} bpm · ${formatTakenAt(reading.takenAtEpochMs)}",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EmptyReadingTile() {
    Tile {
        Text(text = "No readings yet", style = MaterialTheme.typography.title3)
        Spacer(Modifier.height(2.dp))
        Text(
            text = "One minute, once a day",
            style = MaterialTheme.typography.caption1,
            color = MaterialTheme.colors.secondary,
        )
    }
}
