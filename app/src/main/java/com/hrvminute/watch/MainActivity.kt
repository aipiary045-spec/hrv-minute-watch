package com.hrvminute.watch

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hrvminute.watch.ui.HistoryScreen
import com.hrvminute.watch.ui.HomeScreen
import com.hrvminute.watch.ui.HrvTheme
import com.hrvminute.watch.ui.RecordingScreen
import com.hrvminute.watch.ui.ResultScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HrvTheme {
                val viewModel: HrvViewModel = viewModel(factory = HrvViewModel.factory(applicationContext))
                HrvApp(viewModel)
            }
        }
    }
}

@Composable
private fun HrvApp(viewModel: HrvViewModel) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val readings by viewModel.readings.collectAsStateWithLifecycle()
    val record by viewModel.record.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            viewModel.startReading()
        } else {
            viewModel.onBodySensorsDenied()
        }
    }

    val requestReading: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.BODY_SENSORS,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.startReading()
        } else {
            permissionLauncher.launch(Manifest.permission.BODY_SENSORS)
        }
    }

    BackHandler(enabled = screen != Screen.Home) { viewModel.back() }

    when (val current = screen) {
        Screen.Home -> HomeScreen(
            last = readings.firstOrNull(),
            onNewReading = requestReading,
            onHistory = viewModel::openHistory,
        )

        Screen.Recording -> RecordingScreen(
            state = record,
            onCancel = viewModel::cancelReading,
        )

        Screen.History -> HistoryScreen(
            readings = readings,
            onDelete = viewModel::deleteReading,
        )

        is Screen.Result -> ResultScreen(
            result = current,
            onDone = viewModel::back,
            onTryAgain = requestReading,
        )
    }
}
