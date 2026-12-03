package com.example.pulsemesh_android.mesh

import android.content.Context
import com.example.pulsemesh_android.data.LocalStore
import com.example.pulsemesh_android.hardware.AlertEngine
import com.example.pulsemesh_android.hardware.LocationHelper
import com.example.pulsemesh_android.hardware.SmsHelper
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.PacketMode
import com.example.pulsemesh_android.model.UserProfile
import com.google.gson.Gson

class MeshController(context: Context) {
    private val store = LocalStore(context.applicationContext)
    private val gson = Gson()
    private val alertEngine = AlertEngine(context.applicationContext)
    private val locationHelper = LocationHelper(context.applicationContext)
    private val smsHelper = SmsHelper(context.applicationContext)

    private val clearPrefs = context.applicationContext.getSharedPreferences("pulsemesh_clear", Context.MODE_PRIVATE)
    private var clearedAt: Long = clearPrefs.getLong("cleared_at", 0L)

    private val edgePrefs = context.applicationContext.getSharedPreferences("pulsemesh_edge", Context.MODE_PRIVATE)

    var profile: UserProfile = store.getProfile() ?: UserProfile(displayName = "Survivor").also { store.saveProfile(it) }
        private set

    private val seenIds = mutableSetOf<String>()
    private val mesh = NearbyMeshManager(context.applicationContext, profile.guestId)

    var onNewPacket: ((MeshPacket) -> Unit)? = null
    var onPeerCountChanged: ((Int) -> Unit)? = null
    var onStatus: ((String) -> Unit)? = null

    fun start() {
        store.getPackets().filter { it.ts > clearedAt }.forEach { seenIds.add(it.id) }
        mesh.onPacketReceived = { fromId, bytes -> handleIncoming(fromId, bytes) }
        mesh.onPeerChanged = { onPeerCountChanged?.invoke(it) }
        mesh.onStatusChanged = { onStatus?.invoke(it) }
        mesh.onPeerConnected = { resendStoredSos() }
        mesh.start()
    }

    fun peerCount(): Int = mesh.peerCount()

    fun getHistory(): List<MeshPacket> = store.getPackets().filter { it.ts > clearedAt }

    fun clearHistory() {
        clearedAt = System.currentTimeMillis()
        clearPrefs.edit().putLong("cleared_at", clearedAt).apply()
        seenIds.clear()
    }

    fun isEdgeSmsEnabled(): Boolean = edgePrefs.getBoolean("edge_enabled", true)

    fun setEdgeSmsEnabled(enabled: Boolean) {
        edgePrefs.edit().putBoolean("edge_enabled", enabled).apply()
    }

    fun hasSignal(): Boolean = smsHelper.hasCellularSignal()

    fun sendTestSms(): Boolean {
        if (!isEdgeSmsEnabled()) return false
        if (profile.emergencySmsNumber.isBlank()) return false
        val packet = MeshPacket(
            mode = PacketMode.CHAT,
            cat = AlertCategory.CUSTOM.code,
            ttl = 3,
            srcId = profile.guestId,
            srcName = profile.displayName,
            payload = "PulseMesh test SMS - Edge SMS is working"
        )
        return smsHelper.sendEdgeSms(packet, profile.emergencySmsNumber)
    }

    fun saveEmergencyNumber(number: String) {
        profile = profile.copy(emergencySmsNumber = number.trim())
        store.saveProfile(profile)
    }

    fun muteCurrentAlert() {
        alertEngine.muteCurrentAlert()
    }

    fun sendChat(text: String): MeshPacket {
        val packet = MeshPacket(
            mode = PacketMode.CHAT,
            cat = AlertCategory.CUSTOM.code,
            ttl = 3,
            srcId = profile.guestId,
            srcName = profile.displayName,
            payload = text
        )
        deliverOwn(packet)
        return packet
    }

    fun sendSos(category: AlertCategory, text: String, lat: Double? = null, lng: Double? = null): MeshPacket {
        val packet = MeshPacket(
            mode = PacketMode.SOS,
            cat = category.code,
            ttl = 5,
            srcId = profile.guestId,
            srcName = profile.displayName,
            emergencyNumber = profile.emergencySmsNumber,
            lat = lat,
            lng = lng,
            payload = text
        )
        deliverOwn(packet)
        return packet
    }

    fun sendSosWithGps(category: AlertCategory, text: String, onDone: (MeshPacket) -> Unit) {
        locationHelper.getLocation { lat, lng, _ ->
            val packet = sendSos(category, text, lat, lng)
            onDone(packet)
        }
    }

    private fun deliverOwn(packet: MeshPacket) {
        seenIds.add(packet.id)
        store.savePacket(packet)
        mesh.sendToAll(gson.toJson(packet).toByteArray(Charsets.UTF_8))
        onNewPacket?.invoke(packet)
    }

    private fun handleIncoming(fromEndpointId: String, bytes: ByteArray) {
        val packet = runCatching { gson.fromJson(String(bytes, Charsets.UTF_8), MeshPacket::class.java) }.getOrNull() ?: return
        if (packet.ts <= clearedAt) return
        val isNew: Boolean = synchronized(seenIds) { seenIds.add(packet.id) }
        if (!isNew) return
        store.savePacket(packet)
        onNewPacket?.invoke(packet)
        if (packet.mode == PacketMode.SOS) {
            alertEngine.trigger(packet)
            tryEdgeSms(packet)
        } else if (packet.mode == PacketMode.CHAT) {
            alertEngine.triggerChatTick()
        }
        if (packet.ttl > 0 && packet.srcId != profile.guestId) {
            val relayed = packet.copy(ttl = packet.ttl - 1, hops = packet.hops + 1)
            mesh.sendToAllExcept(fromEndpointId, gson.toJson(relayed).toByteArray(Charsets.UTF_8))
        }
    }

    private fun tryEdgeSms(packet: MeshPacket) {
        if (!isEdgeSmsEnabled()) return
        if (packet.smsSent) return
        val number = packet.emergencyNumber.ifBlank { profile.emergencySmsNumber }
        if (number.isBlank()) return
        val sent = smsHelper.sendEdgeSms(packet, number)
        if (sent) {
            store.savePacket(packet.copy(smsSent = true))
            val ack = MeshPacket(
                mode = PacketMode.SMS_SENT_ACK,
                cat = packet.cat,
                ttl = 3,
                srcId = profile.guestId,
                srcName = profile.displayName,
                payload = "SMS_SENT:${packet.id}"
            )
            seenIds.add(ack.id)
            store.savePacket(ack)
            mesh.sendToAll(gson.toJson(ack).toByteArray(Charsets.UTF_8))
            onNewPacket?.invoke(ack)
        }
    }

    private fun resendStoredSos() {
        val recent = getHistory()
            .filter { it.mode == PacketMode.SOS && it.ttl > 0 }
            .takeLast(5)
        recent.forEach { mesh.sendToAll(gson.toJson(it).toByteArray(Charsets.UTF_8)) }
    }

    fun stop() {
        alertEngine.stop()
        mesh.stop()
    }
}