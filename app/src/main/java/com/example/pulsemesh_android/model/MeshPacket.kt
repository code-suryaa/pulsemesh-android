package com.example.pulsemesh_android.model

import java.util.UUID

enum class AlertCategory(val code: Int, val label: String) {
    MEDICAL(1, "Medical"),
    FIRE(2, "Fire"),
    EARTHQUAKE(3, "Earthquake"),
    CUSTOM(4, "Custom");

    companion object {
        fun fromCode(code: Int): AlertCategory =
            entries.find { it.code == code } ?: CUSTOM
    }
}

enum class PacketMode {
    CHAT,
    SOS,
    ACK,
    SMS_SENT_ACK
}

enum class AlertRingMode {
    RING_AND_VIBRATE,
    VIBRATE_ONLY,
    RING_ONLY
}

data class UserProfile(
    val guestId: String = "PM-" + UUID.randomUUID().toString().take(6).uppercase(),
    val displayName: String,
    val bloodGroup: String = "",
    val emergencySmsNumber: String = ""
)

data class MeshPacket(
    val ver: Int = 1,
    val id: String = UUID.randomUUID().toString().take(8),
    val mode: PacketMode,
    val cat: Int = AlertCategory.CUSTOM.code,
    val ttl: Int = 5,
    val hops: Int = 0,
    val srcId: String,
    val srcName: String,
    val emergencyNumber: String = "",
    val lat: Double? = null,
    val lng: Double? = null,
    val accMeters: Float? = null,
    val payload: String,
    val smsSent: Boolean = false,
    val ts: Long = System.currentTimeMillis()
)