package com.samsung.android.service.health.tracking.data;

import java.util.List;

/** Compile-only stand-in. See HealthTrackingService in this folder's parent. */
public class ValueKey<T> {

    public static class HeartRateSet {
        public static final ValueKey<Integer> HEART_RATE = new ValueKey<Integer>();
        public static final ValueKey<Integer> HEART_RATE_STATUS = new ValueKey<Integer>();
        public static final ValueKey<List<Integer>> IBI_LIST = new ValueKey<List<Integer>>();
        public static final ValueKey<List<Integer>> IBI_STATUS_LIST = new ValueKey<List<Integer>>();
    }
}
