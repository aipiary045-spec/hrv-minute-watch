# The Samsung SDK resolves tracker classes reflectively inside Health Sensor Service.
-keep class com.samsung.android.service.health.** { *; }
-dontwarn com.samsung.android.service.health.**
