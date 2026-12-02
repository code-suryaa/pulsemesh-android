package com.example.pulsemesh_android.mesh

import android.content.Context
import com.example.pulsemesh_android.data.LocalStore
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.PacketMode
import com.example.pulsemesh_android.model.UserProfile
import com.google.gson.Gson

class MeshController(context: Context) {

    private val store = LocalStore(context.applicationContext)
    private val gson = Gson()

    // Profile nahi hai to ek baar banao aur save karo, dobara nahi badlega
    val profile: UserProfile = store.getProfile()
        ?: UserProfile(displayName = "Survivor").also { store.saveProfile(it) }

    private val seenIds = mutableSetOf<String>()
    private val mesh = NearbyMeshManager(context.applicationContext, profile.guestId)

    var onNewPacket: ((MeshPacket) -> Unit)? = null
    var onPeerCountChanged: ((Int) -> Unit)? = null
    var onStatus: ((String) -> Unit)? = null

    fun start() {
        // Purane packets ke IDs load karo, taaki restart ke baad bhi duplicate na aaye
        store.getPackets().forEach { seenIds.add(it.id) }

        mesh.onPacketReceived = { fromId, bytes -> handleIncoming(fromId, bytes) }
        mesh.onPeerChanged = { onPeerCountChanged?.invoke(it) }
        mesh.onStatusChanged = { onStatus?.invoke(it) }
        mesh.onPeerConnected = { resendStoredSos() }
        mesh.start()
    }

    fun peerCount(): Int = mesh.peerCount()

    fun getHistory(): List<MeshPacket> = store.getPackets()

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
            lat = lat,
            lng = lng,
            payload = text
        )
        deliverOwn(packet)
        return packet
    }

    private fun deliverOwn(packet: MeshPacket) {
        seenIds.add(packet.id)
        store.savePacket(packet)
        mesh.sendToAll(gson.toJson(packet).toByteArray(Charsets.UTF_8))
        onNewPacket?.invoke(packet)
    }

    private fun handleIncoming(fromEndpointId: String, bytes: ByteArray) {
        val packet = runCatching {
            gson.fromJson(String(bytes, Charsets.UTF_8), MeshPacket::class.java)
        }.getOrNull() ?: return

        // Deduplication: ye packet pehle dekh chuke hain to dobara kuch mat karo
        val isNew: Boolean = synchronized(seenIds) { seenIds.add(packet.id) }
        if (!isNew) return

        store.savePacket(packet)
        onNewPacket?.invoke(packet)

        // Multi-hop relay: TTL bacha hai aur packet mera khud ka nahi hai to aage bhejo
        if (packet.ttl > 0 && packet.srcId != profile.guestId) {
            val relayed = packet.copy(ttl = packet.ttl - 1, hops = packet.hops + 1)
            mesh.sendToAllExcept(fromEndpointId, gson.toJson(relayed).toByteArray(Charsets.UTF_8))
        }
    }

    private fun resendStoredSos() {
        // Store-and-forward: naya peer aaya to last 5 SOS dobara bhejo
        val recent = store.getPackets()
            .filter { it.mode == PacketMode.SOS && it.ttl > 0 }
            .takeLast(5)
        recent.forEach {
            mesh.sendToAll(gson.toJson(it).toByteArray(Charsets.UTF_8))
        }
    }

    fun stop() {
        mesh.stop()
    }
}