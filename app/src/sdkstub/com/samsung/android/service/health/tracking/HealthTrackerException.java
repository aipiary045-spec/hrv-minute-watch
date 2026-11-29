package com.samsung.android.service.health.tracking;

import android.app.Activity;

/** Compile-only stand-in. See HealthTrackingService in this folder. */
public class HealthTrackerException extends Exception {

    public static final int PACKAGE_NOT_INSTALLED = 0;
    public static final int OLD_PLATFORM_VERSION = 1;

    public int getErrorCode() {
        return PACKAGE_NOT_INSTALLED;
    }

    public boolean hasResolution() {
        return false;
    }

    public void resolve(Activity activity) {
        throw new IllegalStateException("Samsung Health Sensor SDK missing");
    }
}
