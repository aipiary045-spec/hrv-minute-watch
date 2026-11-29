package com.samsung.android.service.health.tracking;

import com.samsung.android.service.health.tracking.data.DataPoint;

import java.util.List;

/** Compile-only stand-in. See HealthTrackingService in this folder. */
public class HealthTracker {

    public void setEventListener(TrackerEventListener listener) {
        throw new IllegalStateException("Samsung Health Sensor SDK missing");
    }

    public void unsetEventListener() {
    }

    public boolean flush() {
        return false;
    }

    public enum TrackerError {
        PERMISSION_ERROR,
        SDK_POLICY_ERROR,
        UNKNOWN
    }

    public interface TrackerEventListener {
        void onDataReceived(List<DataPoint> data);

        void onFlushCompleted();

        void onError(TrackerError error);
    }
}
