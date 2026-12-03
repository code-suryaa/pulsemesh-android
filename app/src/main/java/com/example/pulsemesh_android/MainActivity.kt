package com.example.pulsemesh_android

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.pulsemesh_android.data.LocalStore
import com.example.pulsemesh_android.mesh.MeshController
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.UserProfile
import com.example.pulsemesh_android.service.MeshForegroundService
import com.example.pulsemesh_android.ui.ChatScreen
import com.example.pulsemesh_android.ui.GuestLoginScreen
import com.example.pulsemesh_android.ui.MeshHomeScreen
import com.example.pulsemesh_android.ui.PulseCyan
import com.example.pulsemesh_android.ui.RadarScreen
import com.example.pulsemesh_android.ui.SosScreen

class MainActivity : ComponentActivity() {
    private lateinit var controller: MeshController
    private var lastSosTime = 0L
    private var peerCount by mutableStateOf(0)
    private var status by mutableStateOf("Starting...")
    private var messages by mutableStateOf<List<MeshPacket>>(emptyList())
    private var emergencyNumber by mutableStateOf("")
    private var userProfile by mutableStateOf<UserProfile?>(null)
    private var selectedTab by mutableStateOf("MESH")
    private var lastLoc by mutableStateOf("No GPS yet — go outdoors for a fix")
    private var edgeSmsReady by mutableStateOf(false)
    private var edgeSmsEnabled by mutableStateOf(true)

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val allGranted = result.values.all { it }
        status = if (allGranted) "Permissions granted" else "Some permissions denied - mesh may not work"
        controller.start()
    }

    private val smsPermissionLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        edgeSmsReady = result.values.all { it }
        status = if (edgeSmsReady) "SMS permission granted - Edge SMS ready" else "SMS permission denied"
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

    private fun startMesh() {
        if (::controller.isInitialized) return
        controller = MeshController(this)
        controller.onPeerCountChanged = { peerCount = it }
        controller.onStatus = { status = it }
        controller.onNewPacket = { packet -> messages = (messages + packet).takeLast(20) }
        messages = controller.getHistory()
        emergencyNumber = controller.profile.emergencySmsNumber
        edgeSmsReady = ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        edgeSmsEnabled = controller.isEdgeSmsEnabled()
        val serviceIntent = Intent(this, MeshForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        permissionLauncher.launch(requiredPermissions())
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            if (::controller.isInitialized) {
                controller.muteCurrentAlert()
                status = "Alarm muted via volume button"
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        userProfile = LocalStore(this).getProfile()
        if (userProfile != null) startMesh()
        setContent {
            val profile = userProfile
            if (profile == null) {
                GuestLoginScreen(onLogin = { name, number, blood ->
                    val newProfile = UserProfile(displayName = name, bloodGroup = blood, emergencySmsNumber = number)
                    LocalStore(this@MainActivity).saveProfile(newProfile)
                    userProfile = newProfile
                    startMesh()
                })
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().background(Color(0xFF050816)).padding(top = 32.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("PULSEMESH", color = PulseCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        Text("${profile.displayName} • ${profile.guestId}", color = Color.White, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        listOf("MESH", "CHAT", "SOS", "RADAR").forEach { tab ->
                            Button(
                                onClick = { selectedTab = tab },
                                modifier = Modifier.weight(1f).padding(end = 4.dp).height(40.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selectedTab == tab) PulseCyan else Color.White.copy(alpha = 0.08f),
                                    contentColor = if (selectedTab == tab) Color.Black else Color.White
                                )
                            ) { Text(tab, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    when (selectedTab) {
                        "MESH" -> MeshHomeScreen(
                            profile = profile,
                            peerCount = peerCount,
                            status = status,
                            emergencyNumber = emergencyNumber,
                            onEmergencyChange = { emergencyNumber = it },
                            onSaveEmergency = { controller.saveEmergencyNumber(emergencyNumber); status = "Emergency number saved" },
                            onEnableSms = {
                                if (!edgeSmsReady) {
                                    smsPermissionLauncher.launch(arrayOf(Manifest.permission.SEND_SMS, Manifest.permission.READ_PHONE_STATE))
                                } else {
                                    val newVal = !edgeSmsEnabled
                                    controller.setEdgeSmsEnabled(newVal)
                                    edgeSmsEnabled = newVal
                                    status = if (newVal) "Edge SMS enabled" else "Edge SMS disabled"
                                }
                            },
                            onMute = { controller.muteCurrentAlert(); status = "Alarm muted - relay still ON" },
                            onGoChat = { selectedTab = "CHAT" },
                            onGoSos = { selectedTab = "SOS" },
                            gpsText = lastLoc,
                            edgeSmsReady = edgeSmsReady,
                            edgeSmsEnabled = edgeSmsEnabled,
                            hasSignal = if (::controller.isInitialized) controller.hasSignal() else false,
                            onTestSms = {
                                val sent = controller.sendTestSms()
                                status = if (sent) "Test SMS sent to ${controller.profile.emergencySmsNumber}" else "Test SMS failed — check signal + number"
                            }
                        )
                        "CHAT" -> ChatScreen(
                            messages = messages,
                            myId = controller.profile.guestId,
                            onSend = { controller.sendChat(it) },
                            onClear = { controller.clearHistory(); messages = emptyList() }
                        )
                        "SOS" -> SosScreen(
                            onTrigger = { cat ->
                                val now = System.currentTimeMillis()
                                if (now - lastSosTime < 10000L) {
                                    status = "Wait 10s between SOS"
                                } else {
                                    lastSosTime = now
                                    status = "Getting GPS..."
                                    controller.sendSosWithGps(cat, "SOS ${cat.label} - need help") { packet ->
                                        if (packet.lat != null && packet.lng != null) {
                                            lastLoc = "Lat ${packet.lat}, Lng ${packet.lng}"
                                            status = "SOS sent • Loc: ${packet.lat}, ${packet.lng}"
                                        } else {
                                            status = "SOS sent — NO GPS"
                                        }
                                    }
                                }
                            },
                            onMute = { controller.muteCurrentAlert(); status = "Alarm muted - relay still ON" }
                        )
                        "RADAR" -> RadarScreen(peerCount = peerCount, status = status)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        stopService(Intent(this, MeshForegroundService::class.java))
        if (::controller.isInitialized) controller.stop()
        super.onDestroy()
    }
}