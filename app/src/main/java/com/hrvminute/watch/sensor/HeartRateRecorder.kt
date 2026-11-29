package com.hrvminute.watch.sensor

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.samsung.android.service.health.tracking.ConnectionListener
import com.samsung.android.service.health.tracking.HealthTracker
import com.samsung.android.service.health.tracking.HealthTrackerException
import com.samsung.android.service.health.tracking.HealthTrackingService
import com.samsung.android.service.health.tracking.data.DataPoint
import com.samsung.android.service.health.tracking.data.HealthTrackerType
import com.samsung.android.service.health.tracking.data.ValueKey

/**
 * Thin wrapper over the Samsung Health Sensor SDK: connects to Health Sensor Service, checks that
 * HEART_RATE_CONTINUOUS (heart rate + IBI) is supported, collects inter-beat intervals and reports
 * any problem as a message instead of throwing.
 *
 * All callbacks are delivered on the main thread. [stop] is idempotent and must be called when the
 * session ends, otherwise the sensor keeps running and drains the battery.
 */
class HeartRateRecorder(
    private val context: Context,
    private val listener: Listener,
) {

    interface Listener {
        /** Service connected, capability confirmed and the tracker is delivering data. */
        fun onReady()

        /** @param newIntervals how many IBIs arrived in this batch; [pulse] is the latest valid bpm. */
        fun onData(newIntervals: Int, pulse: Int?)

        /** The session cannot continue; [reason] is already user presentable. */
        fun onFailure(reason: String)
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val intervals = ArrayList<Int>()

    private var service: HealthTrackingService? = null
    private var tracker: HealthTracker? = null
    private var stopped = false
    private var lastPulse: Int? = null

    fun start() {
        if (service != null) return
        stopped = false
        intervals.clear()
        lastPulse = null

        val connectionListener = object : ConnectionListener {
            override fun onConnectionSuccess() {
                mainHandler.post { handleConnected() }
            }

            override fun onConnectionEnded() {
                // Nothing to do: a finished or cancelled session has already cleaned up.
            }

            override fun onConnectionFailed(exception: HealthTrackerException) {
                val reason = describe(exception)
                mainHandler.post { if (!stopped) listener.onFailure(reason) }
            }
        }

        try {
            val created = HealthTrackingService(connectionListener, context)
            service = created
            created.connectService()
        } catch (error: Throwable) {
            mainHandler.post { if (!stopped) listener.onFailure(describe(error)) }
            release()
        }
    }

    fun stop() {
        stopped = true
        val currentTracker = tracker
        tracker = null
        if (currentTracker != null) {
            runCatching { currentTracker.unsetEventListener() }
        }
        release()
    }

    /** Snapshot of everything collected so far, in milliseconds. */
    fun collectedIntervals(): List<Int> = intervals.toList()

    private fun handleConnected() {
        if (stopped) {
            release()
            return
        }
        val currentService = service
        if (currentService == null) {
            listener.onFailure("Lost the connection to Health Sensor Service.")
            return
        }

        try {
            val supported = currentService.trackingCapability?.supportHealthTrackerTypes.orEmpty()
            if (!supported.contains(HealthTrackerType.HEART_RATE_CONTINUOUS)) {
                listener.onFailure(
                    "This watch does not offer continuous heart-rate/IBI tracking. " +
                        "Heart rate variability needs a Galaxy Watch4 or newer with Health Sensor Service.",
                )
                stop()
                return
            }

            val newTracker = currentService.getHealthTracker(HealthTrackerType.HEART_RATE_CONTINUOUS)
            tracker = newTracker
            newTracker.setEventListener(eventListener)
            listener.onReady()
        } catch (error: Throwable) {
            tracker = null
            listener.onFailure(describe(error))
            stop()
        }
    }

    private val eventListener = object : HealthTracker.TrackerEventListener {

        override fun onDataReceived(data: List<DataPoint>) {
            val batch = ArrayList<Int>()
            var batchPulse: Int? = null

            for (point in data) {
                val pulse = point.getValue(ValueKey.HeartRateSet.HEART_RATE)
                val pulseStatus = point.getValue(ValueKey.HeartRateSet.HEART_RATE_STATUS)
                if (pulse != null && pulse > 0 && pulseStatus == STATUS_SUCCESS) {
                    batchPulse = pulse
                }

                val ibis = point.getValue(ValueKey.HeartRateSet.IBI_LIST) ?: continue
                val statuses = point.getValue(ValueKey.HeartRateSet.IBI_STATUS_LIST)
                if (statuses == null) {
                    // Older sensors may not report per-beat status. Keepers are filtered later anyway.
                    ibis.filterNotNullTo(batch)
                } else if (statuses.size == ibis.size) {
                    for (index in ibis.indices) {
                        val ibi = ibis[index]
                        if (ibi != null && statuses[index] == STATUS_SUCCESS) {
                            batch.add(ibi)
                        }
                    }
                }
            }

            if (batch.isEmpty() && batchPulse == null) return

            mainHandler.post {
                if (stopped) return@post
                intervals.addAll(batch)
                if (batchPulse != null) lastPulse = batchPulse
                listener.onData(newIntervals = batch.size, pulse = batchPulse ?: lastPulse)
            }
        }

        override fun onFlushCompleted() = Unit

        override fun onError(error: HealthTracker.TrackerError) {
            val reason = when (error) {
                HealthTracker.TrackerError.PERMISSION_ERROR ->
                    "The body sensors permission is missing. Allow it for HRV Minute in the watch's app permissions."

                HealthTracker.TrackerError.SDK_POLICY_ERROR ->
                    "Samsung blocked this app. Turn on developer mode in Settings > Apps > Health Sensor Service, " +
                        "or register this build's package name and SHA-256 signature with Samsung."

                else -> "The heart-rate sensor reported an error ($error)."
            }
            mainHandler.post { if (!stopped) listener.onFailure(reason) }
        }
    }

    private fun release() {
        val currentService = service
        service = null
        if (currentService != null) {
            runCatching { currentService.disconnectService() }
        }
    }

    private fun describe(exception: HealthTrackerException): String =
        when (exception.errorCode) {
            HealthTrackerException.PACKAGE_NOT_INSTALLED ->
                "Health Sensor Service is not installed on this watch."

            HealthTrackerException.OLD_PLATFORM_VERSION ->
                "Health Sensor Service is too old. Update it on the watch, then try again."

            else -> "Could not connect to Health Sensor Service (error ${exception.errorCode})."
        }

    private fun describe(error: Throwable): String = when (error) {
        is NoClassDefFoundError, is ClassNotFoundException ->
            "The Samsung Health Sensor SDK is not part of this build. " +
                "Put samsung-health-sensor-api.aar in app/libs and rebuild."

        else -> "Could not start the heart-rate sensor: ${error.message ?: error::class.java.simpleName}"
    }

    private companion object {
        const val STATUS_SUCCESS = 1
    }
}
