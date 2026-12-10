package com.example.pulsemesh_android.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsemesh_android.model.AlertCategory
import com.example.pulsemesh_android.model.MeshPacket
import com.example.pulsemesh_android.model.PacketMode
import com.example.pulsemesh_android.model.UserProfile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MeshHomeScreen(
    profile: UserProfile,
    peerCount: Int,
    status: String,
    emergencyNumber: String,
    onEmergencyChange: (String) -> Unit,
    onSaveEmergency: () -> Unit,
    edgeSmsEnabled: Boolean,
    onEdgeSmsToggle: () -> Unit,
    hasSignal: Boolean,
    onTestSms: () -> Unit,
    gpsText: String,
    onSosClick: () -> Unit,
    onOpenChat: () -> Unit,
    onMuteAlarm: () -> Unit,
    onRestartMesh: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0D1B2E).copy(alpha = 0.75f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MeshLogo(Modifier.size(36.dp))
            Spacer(Modifier.width(10.dp))
            Text("PULSEMESH", color = PulseCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, PulseCyan.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("${profile.displayName} · ${profile.guestId}", color = PulseWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(if (peerCount > 0) "$peerCount Nodes Live" else "Searching for peers...", color = PulseMuted, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("$peerCount", color = PulseCyan, fontSize = 72.sp, fontWeight = FontWeight.Bold)
            Text(status, color = PulseWhite, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusChip("Airplane OK")
                StatusChip("0 KB Internet")
                StatusChip("TTL 5")
            }
        }
        Button(
            onClick = onRestartMesh,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = PulseCyan),
            border = BorderStroke(1.5.dp, PulseCyan)
        ) {
            Text("Restart Mesh", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlaceGlyph(Modifier.size(20.dp), PulseCyan)
                        Spacer(Modifier.width(6.dp))
                        Text("GPS Location", color = PulseCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(gpsText, color = PulseWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Offline GPS — no internet needed", color = PulseMuted, fontSize = 12.sp)
                }
                Spacer(Modifier.width(10.dp))
                MiniMap(Modifier.size(96.dp))
            }
        }
        DarkCard(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Edge SMS", color = PulseWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    Text(if (hasSignal) "Signal: Yes — SMS can go" else "Signal: No — SMS needs signal", color = PulseMuted, fontSize = 13.sp)
                }
                Switch(
                    checked = edgeSmsEnabled,
                    onCheckedChange = { onEdgeSmsToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PulseWhite,
                        checkedTrackColor = PulseGreen,
                        uncheckedThumbColor = PulseMuted,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.15f)
                    )
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onTestSms,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = PulseCyan),
                border = BorderStroke(1.5.dp, PulseCyan)
            ) {
                SendGlyph(Modifier.size(20.dp), PulseCyan)
                Spacer(Modifier.width(8.dp))
                Text("Send Test SMS", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(profile.displayName, color = PulseWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("${profile.guestId}  •  Blood: ${profile.bloodGroup}", color = PulseMuted, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            TextField(
                value = emergencyNumber,
                onValueChange = onEmergencyChange,
                label = { Text("Emergency SMS Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.06f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                    focusedTextColor = PulseWhite,
                    unfocusedTextColor = PulseWhite,
                    focusedLabelColor = PulseMuted,
                    unfocusedLabelColor = PulseMuted
                )
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onSaveEmergency,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = PulseDeep)
            ) { Text("Save Emergency Number", fontWeight = FontWeight.Bold) }
        }
        Button(
            onClick = onSosClick,
            modifier = Modifier.fillMaxWidth(0.62f).height(64.dp).align(Alignment.CenterHorizontally),
            shape = RoundedCornerShape(32.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PulseRed, contentColor = PulseWhite)
        ) { Text("SOS", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onOpenChat,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan.copy(alpha = 0.25f), contentColor = PulseCyan)
            ) {
                ChatBubbleGlyph(Modifier.size(20.dp), PulseCyan)
                Spacer(Modifier.width(6.dp))
                Text("Open Chat", fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onMuteAlarm,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = PulseWhite)
            ) {
                BellOffGlyph(Modifier.size(20.dp), PulseWhite)
                Spacer(Modifier.width(6.dp))
                Text("Mute Alarm", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun MiniMap(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pin")
    val pulse by transition.animateFloat(
        initialValue = 10f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing)),
        label = "pinPulse"
    )
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0A1424))
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val road = Color.White.copy(alpha = 0.35f)
            drawLine(road, Offset(w * 0.15f, 0f), Offset(w * 0.35f, h), strokeWidth = 3f)
            drawLine(road, Offset(0f, h * 0.30f), Offset(w, h * 0.45f), strokeWidth = 3f)
            drawLine(road, Offset(w * 0.55f, 0f), Offset(w * 0.75f, h), strokeWidth = 2f)
            drawLine(road, Offset(0f, h * 0.70f), Offset(w, h * 0.60f), strokeWidth = 2f)
            drawCircle(PulseCyan.copy(alpha = 0.35f), radius = pulse, center = Offset(w * 0.45f, h * 0.45f), style = Stroke(width = 3f))
            drawCircle(PulseCyan.copy(alpha = 0.25f), radius = 16f, center = Offset(w * 0.45f, h * 0.45f))
            drawCircle(PulseCyan, radius = 8f, center = Offset(w * 0.45f, h * 0.45f))
        }
    }
}

@Composable
fun ChatScreen(
    profile: UserProfile,
    history: List<MeshPacket>,
    myGuestId: String,
    onClearChat: () -> Unit,
    onSendChat: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val timeFmt = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    LaunchedEffect(history.size) {
        if (history.isNotEmpty()) listState.animateScrollToItem(history.size - 1)
    }
    Column(Modifier.fillMaxSize().imePadding().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0D1B2E).copy(alpha = 0.75f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MeshLogo(Modifier.size(30.dp))
            Spacer(Modifier.width(8.dp))
            Text("PULSEMESH", color = PulseCyan, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.16f))
                    .border(1.dp, PulseCyan.copy(alpha = 0.4f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("${profile.displayName} · ${profile.guestId}", color = PulseWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onClearChat,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f), contentColor = PulseWhite),
                contentPadding = PaddingValues(10.dp)
            ) {
                DeleteGlyph(Modifier.size(20.dp), PulseWhite)
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(state = listState, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(history) { packet ->
                val isMine = packet.srcId == myGuestId
                val isSos = packet.mode == PacketMode.SOS
                val isSafe = packet.mode == PacketMode.CHAT && packet.payload.startsWith("I'm Safe")
                val time = timeFmt.format(Date(packet.ts))
                val meta = if (isMine) "$time · Delivered · offline"
                else if (packet.hops > 0) "$time · Received · ${packet.hops} hop${if (packet.hops > 1) "s" else ""} away"
                else "$time · Received · offline"
                val bubbleBg: Modifier = when {
                    isSos -> Modifier.background(Brush.linearGradient(listOf(Color(0xFFFF6B5E), Color(0xFFD63A2F))))
                    isSafe -> Modifier.background(Brush.linearGradient(listOf(Color(0xFF2FBF71), Color(0xFF1E8E52))))
                    isMine -> Modifier.background(Brush.linearGradient(listOf(Color(0xFF3D8BFF), Color(0xFF2B5FCC))))
                    else -> Modifier.background(Color.White.copy(alpha = 0.22f))
                }
                Box(Modifier.fillMaxWidth(), contentAlignment = if (isMine) Alignment.CenterEnd else Alignment.CenterStart) {
                    Column(
                        Modifier
                            .fillMaxWidth(0.82f)
                            .clip(RoundedCornerShape(28.dp))
                            .then(bubbleBg)
                            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                            .padding(14.dp)
                    ) {
                        if (isSos) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(PulseRed)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) { Text("SOS", color = PulseWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.height(6.dp))
                        } else if (isSafe) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(PulseGreen)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) { Text("SAFE", color = PulseDeep, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.height(6.dp))
                        } else if (!isMine) {
                            Text(packet.srcName, color = PulseCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                        }
                        Text(packet.payload, color = PulseWhite, fontSize = 16.sp)
                        if (packet.lat != null && packet.lng != null) {
                            Spacer(Modifier.height(4.dp))
                            Text("Loc: ${packet.lat}, ${packet.lng}", color = PulseWhite.copy(alpha = 0.85f), fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(meta, color = PulseWhite.copy(alpha = 0.75f), fontSize = 12.sp)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = { onSendChat("I'm Safe — ${profile.displayName} is OK") },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = PulseGreen, contentColor = PulseDeep)
        ) {
            Text("I'm Safe", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(6.dp))
            Text("tap to tell everyone you're OK", fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.22f))
                .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(50))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Type message...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    focusedTextColor = PulseWhite,
                    unfocusedTextColor = PulseWhite,
                    focusedPlaceholderColor = PulseMuted,
                    unfocusedPlaceholderColor = PulseMuted
                )
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = { if (text.isNotBlank()) { onSendChat(text); text = "" } },
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = PulseDeep),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                SendGlyph(Modifier.size(20.dp), PulseDeep)
                Spacer(Modifier.width(4.dp))
                Text("Send", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SosScreen(
    onSos: (AlertCategory) -> Unit,
    onMute: () -> Unit,
    sosStatus: String
) {
    var selected by remember { mutableStateOf(AlertCategory.FIRE) }
    var pressing by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressing) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "sosScale"
    )
    val tipTitle = when (selected) {
        AlertCategory.MEDICAL -> "First Aid — Medical"
        AlertCategory.FIRE -> "Fire — Stay Safe"
        AlertCategory.EARTHQUAKE -> "Earthquake — Stay Safe"
        AlertCategory.CUSTOM -> "Emergency"
    }
    val tip = when (selected) {
        AlertCategory.MEDICAL -> "1. Keep the victim still and warm.\n2. Check breathing — if none, start CPR.\n3. Press clean cloth on heavy bleeding."
        AlertCategory.FIRE -> "1. Stay low below smoke.\n2. Cover nose and mouth with a wet cloth.\n3. Never use lifts — take the stairs."
        AlertCategory.EARTHQUAKE -> "1. Drop, cover and hold on.\n2. Stay away from windows and heavy objects.\n3. After shaking stops, move to open ground."
        AlertCategory.CUSTOM -> "Describe your emergency in the SOS message."
    }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MeshLogo(Modifier.size(34.dp))
            Spacer(Modifier.width(8.dp))
            Text("PulseMesh", color = PulseWhite, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Text("Emergency SOS • Offline Mode", color = PulseMuted, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AlertCategory.values().forEach { cat ->
                val bg by animateColorAsState(
                    targetValue = if (cat == selected) PulseRed else Color.White.copy(alpha = 0.10f),
                    label = "catChip"
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable { selected = cat }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(cat.label, color = PulseWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .aspectRatio(1f)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFFF6B5E), PulseRed)))
                    .pointerInput(selected) {
                        detectTapGestures(
                            onPress = {
                                pressing = true
                                val start = System.currentTimeMillis()
                                val released = tryAwaitRelease()
                                pressing = false
                                if (released && System.currentTimeMillis() - start >= 1500) onSos(selected)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("HOLD TO SOS", color = PulseWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("Hold 1.5s", color = PulseWhite.copy(alpha = 0.85f), fontSize = 14.sp)
                }
            }
        }
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(tipTitle, color = PulseCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(tip, color = PulseWhite, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onMute,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.12f), contentColor = PulseWhite)
            ) {
                BellOffGlyph(Modifier.size(20.dp), PulseWhite)
                Spacer(Modifier.width(6.dp))
                Text("Mute Alarm", fontWeight = FontWeight.Bold)
            }
        }
        if (sosStatus.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(sosStatus, color = PulseMuted, fontSize = 13.sp)
        }
    }
}

@Composable
fun RadarScreen(peerCount: Int, status: String) {
    val transition = rememberInfiniteTransition(label = "radar")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(3000, easing = LinearEasing)),
        label = "sweep"
    )
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TargetGlyph(Modifier.size(30.dp), PulseCyan)
            Spacer(Modifier.width(8.dp))
            Text("PulseMesh", color = PulseWhite, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        Text("Mesh Radar • Offline", color = PulseMuted, fontSize = 14.sp)
        Spacer(Modifier.height(10.dp))
        Text("Radar Scan", color = PulseWhite, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxWidth(0.8f).aspectRatio(1f)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val r = size.width / 2f
                drawCircle(color = PulseCyan.copy(alpha = 0.25f), radius = r, center = c, style = Stroke(width = 2f))
                drawCircle(color = PulseCyan.copy(alpha = 0.20f), radius = r * 0.66f, center = c, style = Stroke(width = 2f))
                drawCircle(color = PulseCyan.copy(alpha = 0.20f), radius = r * 0.33f, center = c, style = Stroke(width = 2f))
                drawLine(PulseCyan.copy(alpha = 0.25f), Offset(c.x - r, c.y), Offset(c.x + r, c.y), strokeWidth = 2f)
                drawLine(PulseCyan.copy(alpha = 0.25f), Offset(c.x, c.y - r), Offset(c.x, c.y + r), strokeWidth = 2f)
                drawLine(PulseCyan.copy(alpha = 0.15f), Offset(c.x - r * 0.7f, c.y - r * 0.7f), Offset(c.x + r * 0.7f, c.y + r * 0.7f), strokeWidth = 2f)
                drawLine(PulseCyan.copy(alpha = 0.15f), Offset(c.x + r * 0.7f, c.y - r * 0.7f), Offset(c.x - r * 0.7f, c.y + r * 0.7f), strokeWidth = 2f)
                rotate(degrees = angle, pivot = c) {
                    drawLine(PulseCyan, c, Offset(c.x + r, c.y), strokeWidth = 4f)
                }
                if (peerCount > 0) {
                    drawCircle(PulseRed, radius = 12f, center = Offset(c.x + 50f, c.y - 60f))
                    drawCircle(PulseGreen, radius = 12f, center = Offset(c.x - 70f, c.y + 40f))
                    drawCircle(PulseCyan, radius = 8f, center = Offset(c.x + 20f, c.y + 70f))
                }
                drawCircle(PulseCyan, radius = 7f, center = c)
            }
        }
        Text("$peerCount node(s) live", color = PulseCyan, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text("Mesh nodes only. No distance shown.", color = PulseWhite, fontSize = 13.sp)
        }
    }
}

@Composable
private fun PlaceGlyph(modifier: Modifier = Modifier, color: Color = PulseCyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color, radius = w * 0.30f, center = Offset(w * 0.5f, h * 0.36f), style = Stroke(width = 2.5f))
        val tip = Path().apply {
            moveTo(w * 0.26f, h * 0.56f)
            lineTo(w * 0.74f, h * 0.56f)
            lineTo(w * 0.5f, h * 0.94f)
            close()
        }
        drawPath(tip, color, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
        drawCircle(color, radius = w * 0.07f, center = Offset(w * 0.5f, h * 0.36f))
    }
}

@Composable
private fun SendGlyph(modifier: Modifier = Modifier, color: Color = PulseCyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val plane = Path().apply {
            moveTo(w * 0.10f, h * 0.52f)
            lineTo(w * 0.90f, h * 0.10f)
            lineTo(w * 0.64f, h * 0.90f)
            lineTo(w * 0.48f, h * 0.62f)
            close()
        }
        drawPath(plane, color, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
    }
}

@Composable
private fun ChatBubbleGlyph(modifier: Modifier = Modifier, color: Color = PulseCyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color, topLeft = Offset(w * 0.08f, h * 0.10f), size = Size(w * 0.84f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f), style = Stroke(width = 2.5f)
        )
        val tail = Path().apply {
            moveTo(w * 0.24f, h * 0.70f)
            lineTo(w * 0.24f, h * 0.92f)
            lineTo(w * 0.44f, h * 0.70f)
            close()
        }
        drawPath(tail, color, style = Stroke(width = 2.5f, join = StrokeJoin.Round))
    }
}

@Composable
private fun BellOffGlyph(modifier: Modifier = Modifier, color: Color = PulseWhite) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawArc(
            color, startAngle = 180f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(w * 0.20f, h * 0.12f), size = Size(w * 0.60f, h * 0.58f),
            style = Stroke(width = 2.5f)
        )
        drawLine(color, Offset(w * 0.14f, h * 0.72f), Offset(w * 0.86f, h * 0.72f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawCircle(color, radius = 2.5f, center = Offset(w * 0.5f, h * 0.84f))
        drawLine(color, Offset(w * 0.12f, h * 0.08f), Offset(w * 0.88f, h * 0.92f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    }
}

@Composable
private fun DeleteGlyph(modifier: Modifier = Modifier, color: Color = PulseWhite) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color, topLeft = Offset(w * 0.20f, h * 0.28f), size = Size(w * 0.60f, h * 0.60f),
            cornerRadius = CornerRadius(3f, 3f), style = Stroke(width = 2.5f)
        )
        drawLine(color, Offset(w * 0.14f, h * 0.22f), Offset(w * 0.86f, h * 0.22f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.38f, h * 0.14f), Offset(w * 0.62f, h * 0.14f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.38f, h * 0.44f), Offset(w * 0.38f, h * 0.72f), strokeWidth = 2f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.62f, h * 0.44f), Offset(w * 0.62f, h * 0.72f), strokeWidth = 2f, cap = StrokeCap.Round)
    }
}

@Composable
private fun TargetGlyph(modifier: Modifier = Modifier, color: Color = PulseCyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val c = Offset(w * 0.5f, h * 0.5f)
        drawCircle(color, radius = w * 0.34f, center = c, style = Stroke(width = 2.5f))
        drawCircle(color, radius = w * 0.09f, center = c)
        drawLine(color, Offset(w * 0.5f, h * 0.02f), Offset(w * 0.5f, h * 0.12f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.88f), Offset(w * 0.5f, h * 0.98f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.02f, h * 0.5f), Offset(w * 0.12f, h * 0.5f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.88f, h * 0.5f), Offset(w * 0.98f, h * 0.5f), strokeWidth = 2.5f, cap = StrokeCap.Round)
    }
}