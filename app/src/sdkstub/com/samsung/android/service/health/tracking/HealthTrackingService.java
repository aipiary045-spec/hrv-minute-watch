package com.samsung.android.service.health.tracking;

import android.content.Context;

import com.samsung.android.service.health.tracking.data.HealthTrackerType;

/**
 * Compile-only stand-in for Samsung's Health Sensor SDK.
 *
 * <p>This folder is only compiled while samsung-health-sensor-api.aar is absent from app/libs.
 * Once the real AAR is in place the Gradle build stops adding this source directory, so this file
 * is never packaged. It exists so the rest of the app can be compiled and unit tested before the
 * SDK is downloaded, and it fails loudly instead of inventing sensor data.
 */
public class HealthTrackingService {

    public HealthTrackingService(ConnectionListener connectionListener, Context context) {
        throw new IllegalStateException(
                "Samsung Health Sensor SDK missing: put samsung-health-sensor-api.aar in app/libs and rebuild");
    }

    public void connectService() {
        throw new IllegalStateException("Samsung Health Sensor SDK missing");
    }

    public void disconnectService() {
    }

    public HealthTracker getHealthTracker(HealthTrackerType healthTrackerType) {
        throw new IllegalStateException("Samsung Health Sensor SDK missing");
    }

    public HealthTrackerCapability getTrackingCapability() {
        throw new IllegalStateException("Samsung Health Sensor SDK missing");
    }
}
