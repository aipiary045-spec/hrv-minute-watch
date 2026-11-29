package com.samsung.android.service.health.tracking;

import com.samsung.android.service.health.tracking.data.HealthTrackerType;

import java.util.Collections;
import java.util.List;

/** Compile-only stand-in. See HealthTrackingService in this folder. */
public class HealthTrackerCapability {

    public List<HealthTrackerType> getSupportHealthTrackerTypes() {
        return Collections.emptyList();
    }
}
