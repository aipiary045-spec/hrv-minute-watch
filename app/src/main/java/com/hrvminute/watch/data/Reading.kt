package com.hrvminute.watch.data

import org.json.JSONObject

/** One saved 60-second reading. Stored on the watch only. */
data class Reading(
    val id: Long,
    val takenAtEpochMs: Long,
    val rmssdMs: Double,
    val sdnnMs: Double,
    val meanBpm: Double,
    val validBeats: Int,
    val durationSeconds: Int,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("takenAt", takenAtEpochMs)
        put("rmssd", rmssdMs)
        put("sdnn", sdnnMs)
        put("bpm", meanBpm)
        put("beats", validBeats)
        put("duration", durationSeconds)
    }

    companion object {
        fun fromJson(json: JSONObject): Reading = Reading(
            id = json.getLong("id"),
            takenAtEpochMs = json.getLong("takenAt"),
            rmssdMs = json.getDouble("rmssd"),
            sdnnMs = json.getDouble("sdnn"),
            meanBpm = json.getDouble("bpm"),
            validBeats = json.optInt("beats"),
            durationSeconds = json.optInt("duration", 60),
        )

        fun listToJson(readings: List<Reading>): String {
            val array = org.json.JSONArray()
            readings.forEach { array.put(it.toJson()) }
            return array.toString()
        }

        fun listFromJson(raw: String?): List<Reading> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val array = org.json.JSONArray(raw)
                buildList {
                    for (index in 0 until array.length()) {
                        add(fromJson(array.getJSONObject(index)))
                    }
                }
            }.getOrDefault(emptyList())
        }
    }
}
