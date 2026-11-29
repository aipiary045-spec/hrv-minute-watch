package com.samsung.android.service.health.tracking;

/** Compile-only stand-in. See HealthTrackingService in this folder. */
public interface ConnectionListener {
    void onConnectionSuccess();

    void onConnectionEnded();

    void onConnectionFailed(HealthTrackerException exception);
}
