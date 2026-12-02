package com.example.pulsemesh_android

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pulsemesh_android.mesh.MeshController
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket

class MainActivity : ComponentActivity() {

    private lateinit var controller: MeshController

    private var peerCount by mutableStateOf(0)
    private var status by mutableStateOf("Starting...")
    private var messages by mutableStateOf<List<MeshPacket>>(emptyList())

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
            val allGranted = result.values.all { it }
            status = if (allGranted) "Permissions granted" else "Some permissions denied - mesh may not work"
            controller.start()
        }

    private fun requiredPermissions(): Array<String> {
        val list = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            list.add(Manifest.permission.BLUETOOTH_SCAN)
            list.add(Manifest.permission.BLUETOOTH_ADVERTISE)
            list.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.NEARBY_WIFI_DEVICES)
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        list.add(Manifest.permission.ACCESS_FINE_LOCATION)
        return list.toTypedArray()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        controller = MeshController(this)
        controller.onPeerCountChanged = { peerCount = it }
        controller.onStatus = { status = it }
        controller.onNewPacket = { packet ->
            messages = (messages + packet).takeLast(20)
        }
        messages = controller.getHistory()

        // SEND_SMS yahan nahi maang rahe, wo Phase 3 me Edge SMS on karne pe maangenge
        permissionLauncher.launch(requiredPermissions())

        setContent {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text("PulseMesh - Phase 2 Test")
                Spacer(Modifier.height(12.dp))
                Text("My ID: ${controller.profile.guestId}")
                Text("Name: ${controller.profile.displayName}")
                Text("Peers: $peerCount")
                Text("Status: $status")
                Spacer(Modifier.height(16.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        controller.sendChat("Hello from ${controller.profile.guestId}")
                    }
                ) { Text("Send Test Chat") }

                Spacer(Modifier.height(8.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        controller.sendSos(AlertCategory.MEDICAL, "TEST SOS Medical - need help")
                    }
                ) { Text("Send Test SOS (Medical)") }

                Spacer(Modifier.height(16.dp))
                Text("Messages:")
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(messages) { packet ->
                        Text("${packet.srcName} [${packet.mode} ttl=${packet.ttl} hops=${packet.hops}] : ${packet.payload}")
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        if (::controller.isInitialized) controller.stop()
        super.onDestroy()
    }
}