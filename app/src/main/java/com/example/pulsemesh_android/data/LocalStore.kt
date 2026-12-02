package com.example.pulsemesh_android.data

import android.content.Context
import com.example.pulsemesh_android.model.AlertRingMode
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.UserProfile
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalStore(context: Context) {

    private val prefs = context.getSharedPreferences("pulsemesh_offline_db", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_PROFILE = "user_profile"
        private const val KEY_PACKETS = "saved_packets"
        private const val KEY_MUTED_IDS = "muted_alert_ids"
        private const val KEY_RING_MODE = "ring_mode"
        private const val KEY_LAST_LAT = "last_lat"
        private const val KEY_LAST_LNG = "last_lng"
        private const val MAX_STORED_PACKETS = 200
    }

    // --- Guest Login Profile ---
    fun saveProfile(profile: UserProfile) {
        prefs.edit().putString(KEY_PROFILE, gson.toJson(profile)).apply()
    }

    fun getProfile(): UserProfile? {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return null
        return runCatching { gson.fromJson(raw, UserProfile::class.java) }.getOrNull()
    }

    // --- Offline Chat & SOS History (Also used for Store-and-Forward) ---
    @Synchronized
    fun savePacket(packet: MeshPacket) {
        val list = getPackets().toMutableList()
        val existingIdx = list.indexOfFirst { it.id == packet.id }
        if (existingIdx >= 0) {
            list[existingIdx] = packet
        } else {
            list.add(packet)
            if (list.size > MAX_STORED_PACKETS) {
                list.removeAt(0)
            }
        }
        prefs.edit().putString(KEY_PACKETS, gson.toJson(list)).apply()
    }

    fun getPackets(): List<MeshPacket> {
        val raw = prefs.getString(KEY_PACKETS, null) ?: return emptyList()
        val type = object : TypeToken<List<MeshPacket>>() {}.type
        return runCatching { gson.fromJson<List<MeshPacket>>(raw, type) }.getOrDefault(emptyList())
    }

    // --- In-APK Mute Registry ---
    fun muteAlertId(alertId: String) {
        val current = getMutedAlertIds().toMutableSet()
        current.add(alertId)
        prefs.edit().putStringSet(KEY_MUTED_IDS, current).apply()
    }

    fun isAlertMuted(alertId: String): Boolean = getMutedAlertIds().contains(alertId)

    fun getMutedAlertIds(): Set<String> =
        prefs.getStringSet(KEY_MUTED_IDS, emptySet())?.toSet() ?: emptySet()

    // --- Vibrate / Ring Preference ---
    fun saveRingMode(mode: AlertRingMode) {
        prefs.edit().putString(KEY_RING_MODE, mode.name).apply()
    }

    fun getRingMode(): AlertRingMode {
        val saved = prefs.getString(KEY_RING_MODE, AlertRingMode.RING_AND_VIBRATE.name)
        return runCatching { AlertRingMode.valueOf(saved!!) }.getOrDefault(AlertRingMode.RING_AND_VIBRATE)
    }

    // --- Cached Last-Known Offline GPS (Indoor Fallback) ---
    fun saveLastLocation(lat: Double, lng: Double) {
        prefs.edit()
            .putString(KEY_LAST_LAT, lat.toString())
            .putString(KEY_LAST_LNG, lng.toString())
            .apply()
    }

    fun getLastLocation(): Pair<Double, Double>? {
        val lat = prefs.getString(KEY_LAST_LAT, null)?.toDoubleOrNull() ?: return null
        val lng = prefs.getString(KEY_LAST_LNG, null)?.toDoubleOrNull() ?: return null
        return Pair(lat, lng)
    }
}