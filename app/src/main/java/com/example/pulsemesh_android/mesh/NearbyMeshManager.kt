package com.example.pulsemesh_android.mesh

import android.content.Context
import android.util.Log
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.ConnectionsClient
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy

class NearbyMeshManager(
    context: Context,
    private val myName: String // guestId, e.g. PM-84F9
) {

    companion object {
        const val SERVICE_ID = "com.example.pulsemesh_android"
        private const val TAG = "NearbyMesh"
    }

    private val client: ConnectionsClient = Nearby.getConnectionsClient(context)
    private val connectedEndpoints = mutableSetOf<String>()
    private val pendingEndpoints = mutableSetOf<String>()

    var onPacketReceived: ((fromEndpointId: String, bytes: ByteArray) -> Unit)? = null
    var onPeerChanged: ((peerCount: Int) -> Unit)? = null
    var onStatusChanged: ((String) -> Unit)? = null
    var onPeerConnected: ((endpointId: String) -> Unit)? = null

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            onPacketReceived?.invoke(endpointId, bytes)
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
            // Not needed for small BYTES packets
        }
    }

    private val connectionLifecycleCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            // Tie-breaker sirf initiate karne ke liye hai, accept sabko karna hai
            client.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            pendingEndpoints.remove(endpointId)
            if (result.status.isSuccess) {
                connectedEndpoints.add(endpointId)
                onPeerChanged?.invoke(connectedEndpoints.size)
                onStatusChanged?.invoke("Connected")
                onPeerConnected?.invoke(endpointId)
            } else {
                connectedEndpoints.remove(endpointId)
                onPeerChanged?.invoke(connectedEndpoints.size)
            }
        }

        override fun onDisconnected(endpointId: String) {
            connectedEndpoints.remove(endpointId)
            pendingEndpoints.remove(endpointId)
            onPeerChanged?.invoke(connectedEndpoints.size)
            onStatusChanged?.invoke("Peer disconnected")
        }
    }

    private val endpointDiscoveryCallback = object : EndpointDiscoveryCallback() {
        override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
            if (connectedEndpoints.contains(endpointId) || pendingEndpoints.contains(endpointId)) return

            // Deterministic tie-breaker: jiska naam chhota hai, wahi connect initiate karega
            // Dusra phone wait karega. Isse dono ek saath request nahi karte.
            val remoteName = info.endpointName
            if (myName < remoteName) {
                pendingEndpoints.add(endpointId)
                client.requestConnection(myName, endpointId, connectionLifecycleCallback)
                    .addOnFailureListener { pendingEndpoints.remove(endpointId) }
            } else {
                Log.d(TAG, "Found $remoteName, waiting for its request")
            }
        }

        override fun onEndpointLost(endpointId: String) {
            connectedEndpoints.remove(endpointId)
            pendingEndpoints.remove(endpointId)
            onPeerChanged?.invoke(connectedEndpoints.size)
        }
    }

    fun start() {
        client.startAdvertising(
            myName, SERVICE_ID, connectionLifecycleCallback,
            AdvertisingOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        ).addOnSuccessListener { onStatusChanged?.invoke("Advertising as $myName") }
            .addOnFailureListener { onStatusChanged?.invoke("Advertising failed: ${it.message}") }

        client.startDiscovery(
            SERVICE_ID, endpointDiscoveryCallback,
            DiscoveryOptions.Builder().setStrategy(Strategy.P2P_CLUSTER).build()
        ).addOnSuccessListener { onStatusChanged?.invoke("Discovering peers...") }
            .addOnFailureListener { onStatusChanged?.invoke("Discovery failed: ${it.message}") }
    }

    fun sendToAll(bytes: ByteArray) {
        connectedEndpoints.toList().forEach { endpointId ->
            client.sendPayload(endpointId, Payload.fromBytes(bytes))
        }
    }

    fun sendToAllExcept(exceptEndpointId: String, bytes: ByteArray) {
        connectedEndpoints.filter { it != exceptEndpointId }.forEach { endpointId ->
            client.sendPayload(endpointId, Payload.fromBytes(bytes))
        }
    }

    fun peerCount(): Int = connectedEndpoints.size

    fun stop() {
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
        connectedEndpoints.clear()
        pendingEndpoints.clear()
    }
}