package com.example.pulsemesh_android

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewTreeObserver
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.pulsemesh_android.mesh.MeshController
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.service.MeshForegroundService
import com.example.pulsemesh_android.ui.ChatScreen
import com.example.pulsemesh_android.ui.GuestLoginScreen
import com.example.pulsemesh_android.ui.LiquidBackground
import com.example.pulsemesh_android.ui.MeshHomeScreen
import com.example.pulsemesh_android.ui.PulseCyan
import com.example.pulsemesh_android.ui.PulseMuted
import com.example.pulsemesh_android.ui.RadarScreen
import com.example.pulsemesh_android.ui.SosScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var controller: MeshController

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            if (::controller.isInitialized) controller.muteCurrentAlert()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App hamesha dark hai, isliye status bar ke icons halke rang ke
        // rahenge — dark background par saaf dikhenge.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        controller = MeshController(this)
        ContextCompat.startForegroundService(this, Intent(this, MeshForegroundService::class.java))
        setContent { PulseMeshApp(controller) }
    }

    override fun onDestroy() {
        if (::controller.isInitialized) controller.stop()
        stopService(Intent(this, MeshForegroundService::class.java))
        super.onDestroy()
    }
}

@Composable
fun PulseMeshApp(controller: MeshController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf(controller.profile) }
    var showLogin by remember { mutableStateOf(profile.displayName == "Survivor") }
    var peerCount by remember { mutableStateOf(0) }
    var status by remember { mutableStateOf("Searching for peers...") }
    var history by remember { mutableStateOf(controller.getHistory()) }
    var emergencyNumber by remember { mutableStateOf(profile.emergencySmsNumber) }
    var edgeSmsEnabled by remember { mutableStateOf(controller.isEdgeSmsEnabled()) }
    var hasSignal by remember { mutableStateOf(controller.hasSignal()) }
    var gpsText by remember { mutableStateOf("No GPS yet — go outdoors for a fix") }
    var sosStatus by remember { mutableStateOf("") }
    var lastSosAt by remember { mutableStateOf(0L) }
    var meshStarted by remember { mutableStateOf(false) }
    // Keyboard khula ho to neeche wala nav bar chhup jayega — input keyboard
    // ke just upar aayega, beech mein gap nahi rahega.
    val view = LocalView.current
    var imeVisible by remember { mutableStateOf(false) }
    DisposableEffect(view) {
        val listener = ViewTreeObserver.OnPreDrawListener {
            imeVisible = ViewCompat.getRootWindowInsets(view)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
            true
        }
        view.viewTreeObserver.addOnPreDrawListener(listener)
        onDispose { view.viewTreeObserver.removeOnPreDrawListener(listener) }
    }
    var smsPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED
        )
    }

    val meshPermissions: Array<String> = mutableListOf<String>().apply {
        add(Manifest.permission.ACCESS_FINE_LOCATION)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            add(Manifest.permission.BLUETOOTH_SCAN)
            add(Manifest.permission.BLUETOOTH_ADVERTISE)
            add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.NEARBY_WIFI_DEVICES)
        }
    }.toTypedArray()

    fun hasMeshPermissions(): Boolean =
        meshPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        }

    // Notification permission (Android 13+) — optional hai: deny karne par
    // bhi mesh chalu hoga, sirf notification nahi aayega.
    fun hasNotificationPermission(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun allNeededPermissions(): Array<String> {
        val list = meshPermissions.toMutableList()
        list.add(Manifest.permission.SEND_SMS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list.toTypedArray()
    }

    fun startMesh() {
        if (meshStarted) return
        controller.onNewPacket = { history = controller.getHistory() }
        controller.onPeerCountChanged = { peerCount = it }
        controller.onStatus = { status = it }
        controller.start()
        meshStarted = true
        hasSignal = controller.hasSignal()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        smsPermissionGranted = result[Manifest.permission.SEND_SMS] == true
        if (hasMeshPermissions()) {
            startMesh()
        } else {
            status = "Permissions needed — mesh cannot start. Allow Bluetooth + Location + Nearby Wi-Fi, then tap Restart Mesh."
        }
        hasSignal = controller.hasSignal()
    }

    LaunchedEffect(Unit) {
        if (hasMeshPermissions() && hasNotificationPermission()) {
            startMesh()
        } else {
            permissionLauncher.launch(allNeededPermissions())
        }
    }

    DisposableEffect(Unit) {
        onDispose { controller.stop() }
    }

    if (showLogin) {
        GuestLoginScreen(onSave = { user ->
            controller.updateProfile(user)
            profile = controller.profile
            emergencyNumber = profile.emergencySmsNumber
            showLogin = false
        })
        return
    }

    val pagerState = rememberPagerState(pageCount = { 4 })
    val selectedTab = pagerState.currentPage

    fun goToTab(index: Int) {
        scope.launch { pagerState.animateScrollToPage(index) }
    }

    fun sendSos(category: AlertCategory) {
        val now = System.currentTimeMillis()
        if (now - lastSosAt < 10_000) {
            sosStatus = "Wait — SOS has a 10 second limit."
            return
        }
        lastSosAt = now
        controller.sendSosWithGps(category, "SOS ${category.label} - need help") { packet ->
            sosStatus = if (packet.lat != null && packet.lng != null) {
                gpsText = "Lat ${packet.lat}, Lng ${packet.lng}"
                "SOS sent • Loc: ${packet.lat}, ${packet.lng}"
            } else {
                "SOS sent — NO GPS"
            }
            history = controller.getHistory()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackground()
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Box(Modifier.weight(1f)) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                    when (page) {
                        0 -> MeshHomeScreen(
                            profile = profile,
                            peerCount = peerCount,
                            status = status,
                            emergencyNumber = emergencyNumber,
                            onEmergencyChange = { emergencyNumber = it },
                            onSaveEmergency = {
                                controller.saveEmergencyNumber(emergencyNumber)
                                status = "Emergency number saved"
                            },
                            edgeSmsEnabled = edgeSmsEnabled,
                            onEdgeSmsToggle = {
                                if (!edgeSmsEnabled && !smsPermissionGranted) {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.SEND_SMS))
                                }
                                val next = !edgeSmsEnabled
                                controller.setEdgeSmsEnabled(next)
                                edgeSmsEnabled = next
                            },
                            hasSignal = hasSignal,
                            onTestSms = {
                                val sent = controller.sendTestSms()
                                status = if (sent) "Test SMS sent to ${profile.emergencySmsNumber}"
                                else "Test SMS failed — check signal, Edge SMS ON, and number"
                            },
                            gpsText = gpsText,
                            onSosClick = { goToTab(2) },
                            onOpenChat = { goToTab(1) },
                            onMuteAlarm = { controller.muteCurrentAlert() },
                            onRestartMesh = {
                                if (!hasMeshPermissions()) {
                                    permissionLauncher.launch(allNeededPermissions())
                                } else {
                                    scope.launch {
                                        controller.stop()
                                        meshStarted = false
                                        status = "Restarting mesh..."
                                        delay(600)
                                        startMesh()
                                    }
                                }
                            }
                        )
                        1 -> ChatScreen(
                            profile = profile,
                            history = history,
                            myGuestId = profile.guestId,
                            onClearChat = {
                                controller.clearHistory()
                                history = controller.getHistory()
                            },
                            onSendChat = { text ->
                                controller.sendChat(text)
                                history = controller.getHistory()
                            }
                        )
                        2 -> SosScreen(
                            onSos = { sendSos(it) },
                            onMute = { controller.muteCurrentAlert() },
                            sosStatus = sosStatus
                        )
                        3 -> RadarScreen(peerCount = peerCount, status = status)
                    }
                }
            }
            if (!imeVisible) {
                BottomNavBar(selectedTab = selectedTab, onSelect = { goToTab(it) })
            }
        }
    }
}

@Composable
private fun BottomNavBar(selectedTab: Int, onSelect: (Int) -> Unit) {
    val items = listOf(
        Triple("Mesh", Icons.Default.Share, 0),
        Triple("Chat", Icons.Default.ChatBubble, 1),
        Triple("SOS", Icons.Default.Warning, 2),
        Triple("Radar", Icons.Default.MyLocation, 3)
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            .navigationBarsPadding()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        Color.White.copy(alpha = 0.18f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(28.dp))
            .padding(top = 10.dp, bottom = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            items.forEach { (label, icon, index) ->
                val selected = selectedTab == index
                val scale by animateFloatAsState(
                    targetValue = if (selected) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                    label = "navScale"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onSelect(index) }
                        .padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (selected) PulseCyan.copy(alpha = 0.22f) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) PulseCyan else PulseMuted,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        label,
                        color = if (selected) PulseCyan else PulseMuted,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}