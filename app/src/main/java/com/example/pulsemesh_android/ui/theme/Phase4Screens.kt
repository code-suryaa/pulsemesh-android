package com.example.pulsemesh_android.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.PacketMode
import com.example.pulsemesh_android.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun StatusChip(label: String, active: Boolean = true) {
    Box(
        modifier = Modifier
            .background(if (active) PulseCyan.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) { Text(label, color = if (active) PulseCyan else PulseMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun MeshHomeScreen(
    profile: UserProfile,
    peerCount: Int,
    status: String,
    emergencyNumber: String,
    onEmergencyChange: (String) -> Unit,
    onSaveEmergency: () -> Unit,
    onEnableSms: () -> Unit,
    onMute: () -> Unit,
    onGoChat: () -> Unit,
    onGoSos: () -> Unit,
    gpsText: String,
    edgeSmsReady: Boolean,
    edgeSmsEnabled: Boolean,
    hasSignal: Boolean,
    onTestSms: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PulseDot(if (peerCount > 0) PulseGreen else PulseAmber)
                    Spacer(Modifier.width(8.dp))
                    Text(if (peerCount > 0) "P2P MESH READY" else "SEARCHING FOR PEERS…", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("$peerCount", color = PulseCyan, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text("Nodes live  •  $status", color = PulseMuted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Row { StatusChip("✈ Airplane OK"); Spacer(Modifier.width(8.dp)); StatusChip("0 KB Internet"); Spacer(Modifier.width(8.dp)); StatusChip("TTL 5") }
            }
        }
        Spacer(Modifier.height(16.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("GPS", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(gpsText, color = PulseMuted, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Row {
                    StatusChip("Edge SMS: ${if (edgeSmsReady) "ON" else "OFF"}", edgeSmsReady)
                    Spacer(Modifier.width(8.dp))
                    StatusChip("Signal: ${if (hasSignal) "Yes" else "No"}", hasSignal)
                }
                Spacer(Modifier.height(10.dp))
                Button(onClick = onTestSms, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)) { Text("Send Test SMS") }
                Text("Test SMS needs signal — turn Airplane Mode OFF on this phone first.", color = PulseMuted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(profile.displayName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("${profile.guestId}  •  Blood: ${profile.bloodGroup.ifBlank { "—" }}", color = PulseMuted, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = emergencyNumber, onValueChange = onEmergencyChange,
                    label = { Text("Emergency SMS Number") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = PulseCyan, unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = PulseCyan, unfocusedLabelColor = PulseMuted, cursorColor = PulseCyan
                    )
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = onSaveEmergency, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = Color.Black)) { Text("Save Emergency Number", fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(8.dp))
                Button(onClick = onEnableSms, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)) {
                    Text(if (edgeSmsReady) "Edge SMS: ${if (edgeSmsEnabled) "ON — Tap to Disable" else "OFF — Tap to Enable"}" else "Enable Edge SMS")
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onGoSos, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = PulseRed, contentColor = Color.White)) { Text("SOS  →", fontWeight = FontWeight.Bold, fontSize = 18.sp) }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onGoChat, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = Color.Black)) { Text("Open Chat", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(10.dp))
            Button(onClick = onMute, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)) { Text("Mute Alarm") }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun ChatScreen(
    messages: List<MeshPacket>,
    myId: String,
    onSend: (String) -> Unit,
    onClear: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Guest Mesh Chat", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(onClick = onClear, colors = ButtonDefaults.buttonColors(containerColor = PulseRed.copy(alpha = 0.2f), contentColor = PulseRed)) { Text("Clear Chat", fontSize = 13.sp) }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(state = listState, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { packet ->
                val isSos = packet.mode == PacketMode.SOS
                val isMine = packet.srcId == myId
                val loc = if (packet.lat != null && packet.lng != null) "  •  Loc: ${packet.lat}, ${packet.lng}" else ""
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start) {
                    Column(
                        modifier = Modifier
                            .background(
                                when {
                                    isSos -> PulseRed.copy(alpha = 0.25f)
                                    isMine -> PulseCyan.copy(alpha = 0.25f)
                                    else -> Color.White.copy(alpha = 0.07f)
                                }, RoundedCornerShape(16.dp)
                            )
                            .padding(12.dp)
                    ) {
                        Text("${packet.srcName}  •  ${packet.mode}  •  hops=${packet.hops}", color = if (isSos) PulseRed else PulseCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(packet.payload, color = Color.White, fontSize = 15.sp)
                        if (loc.isNotBlank()) Text(loc.trim(), color = PulseMuted, fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, onValueChange = { text = it }, placeholder = { Text("Type a message…") },
                singleLine = true, modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = PulseCyan, unfocusedBorderColor = Color.Gray, cursorColor = PulseCyan
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { if (text.isNotBlank()) { onSend(text.trim()); text = "" } },
                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = Color.Black)
            ) { Text("Send", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun SosScreen(
    onTrigger: (AlertCategory) -> Unit,
    onMute: () -> Unit
) {
    var selected by remember { mutableStateOf(AlertCategory.MEDICAL) }
    var holding by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val categories = listOf(
        AlertCategory.MEDICAL to "650Hz  •  Vibrate",
        AlertCategory.FIRE to "2200Hz Double-Pulse",
        AlertCategory.EARTHQUAKE to "Heavy Morse",
        AlertCategory.CUSTOM to "650Hz  •  Morse"
    )
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("⚠  ${selected.label} SOS", color = PulseRed, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    when (selected) {
                        AlertCategory.MEDICAL -> "Check breathing • Keep patient still • Don't move injured person"
                        AlertCategory.FIRE -> "Stay low below smoke • Use stairs, not lift • Block B, 2F"
                        AlertCategory.EARTHQUAKE -> "Drop, Cover, Hold On • Stay away from windows"
                        AlertCategory.CUSTOM -> "Describe your exact location • Stay visible"
                    },
                    color = Color.White, fontSize = 13.sp
                )
                Text("Evacuation guidance for this SOS type.", color = PulseMuted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            categories.take(2).forEach { (cat, tone) ->
                Button(
                    onClick = { selected = cat },
                    modifier = Modifier.weight(1f).height(96.dp).padding(end = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected == cat) PulseRed else Color.White.copy(alpha = 0.07f),
                        contentColor = Color.White
                    )
                ) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(cat.label, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(tone, fontSize = 11.sp, color = PulseMuted) } }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            categories.drop(2).forEach { (cat, tone) ->
                Button(
                    onClick = { selected = cat },
                    modifier = Modifier.weight(1f).height(96.dp).padding(end = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected == cat) PulseRed else Color.White.copy(alpha = 0.07f),
                        contentColor = Color.White
                    )
                ) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(cat.label, fontWeight = FontWeight.Bold, fontSize = 16.sp); Text(tone, fontSize = 11.sp, color = PulseMuted) } }
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .background(if (holding) PulseRed.copy(alpha = 0.7f) else PulseRed, RoundedCornerShape(16.dp))
                .pointerInput(selected) {
                    detectTapGestures(
                        onPress = {
                            holding = true
                            val job = scope.launch {
                                delay(1500L)
                                onTrigger(selected)
                            }
                            tryAwaitRelease()
                            job.cancel()
                            holding = false
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(if (holding) "HOLDING… KEEP HOLDING" else "HOLD 1.5s  •  TRIGGER SOS / SMS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onMute, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = Color.White)) { Text("MUTE ALARM IN APK  (LOCAL ONLY)") }
        Spacer(Modifier.height(8.dp))
        Text("Mute stops the alarm on this phone only — mesh relay keeps running.", color = PulseMuted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun RadarScreen(peerCount: Int, status: String) {
    val transition = rememberInfiniteTransition(label = "radar")
    val angle by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Mesh Radar", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("GNSS  •  Offline GPS  •  $status", color = PulseMuted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        Canvas(modifier = Modifier.size(240.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            drawCircle(color = PulseCyan.copy(alpha = 0.3f), radius = size.width / 2f, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
            drawCircle(color = PulseCyan.copy(alpha = 0.2f), radius = size.width / 3f, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
            drawCircle(color = PulseCyan.copy(alpha = 0.2f), radius = size.width / 6f, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
            rotate(angle, pivot = c) {
                drawArc(color = PulseCyan.copy(alpha = 0.25f), startAngle = -30f, sweepAngle = 60f, useCenter = true, topLeft = Offset(0f, 0f), size = size)
                drawLine(color = PulseCyan, start = c, end = Offset(c.x + size.width / 2f, c.y), strokeWidth = 3f)
            }
            if (peerCount > 0) {
                drawCircle(color = PulseRed, radius = 10f, center = Offset(c.x + 60f, c.y - 50f))
                drawCircle(color = PulseGreen, radius = 8f, center = Offset(c.x - 70f, c.y + 40f))
            } else {
                drawCircle(color = PulseCyan, radius = 8f, center = c)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("$peerCount node(s) live", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Radar shows mesh nodes only — Nearby provides no direction or distance, so no bearing is shown.", color = PulseMuted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Survival Hardware Tools", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Row { StatusChip("Morse Strobe", active = false); Spacer(Modifier.width(8.dp)); StatusChip("3kHz Whistle", active = false); Spacer(Modifier.width(8.dp)); StatusChip("BT Share APK", active = false) }
                Text("These tools are not wired yet — coming in Phase 5.", color = PulseMuted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}