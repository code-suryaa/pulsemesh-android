package com.example.pulsemesh_android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pulsemesh_android.model.UserProfile

@Composable
fun GuestLoginScreen(onSave: (UserProfile) -> Unit) {
    var name by remember { mutableStateOf("") }
    var blood by remember { mutableStateOf("O+") }
    var number by remember { mutableStateOf("") }
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")
    val canSave = name.isNotBlank()

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackground()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            PulseLine(Modifier.fillMaxWidth().height(56.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Welcome to", color = PulseWhite, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("PulseMesh", color = PulseWhite, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Offline Emergency SOS • Guest Login", color = PulseCyan, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                Text("Name", color = PulseCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("e.g. Surya") },
                    leadingIcon = { PersonGlyph(Modifier.size(24.dp)) },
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
                Spacer(Modifier.height(14.dp))
                Text("Blood Group", color = PulseCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    bloodGroups.take(4).forEach { group ->
                        BloodChip(group = group, selected = blood == group, onClick = { blood = group })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    bloodGroups.drop(4).forEach { group ->
                        BloodChip(group = group, selected = blood == group, onClick = { blood = group })
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Emergency Number", color = PulseCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Family number — Edge SMS goes here when you have no signal.",
                    color = PulseMuted, fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                TextField(
                    value = number,
                    onValueChange = { number = it },
                    placeholder = { Text("+91 XXXXX XXXXX") },
                    leadingIcon = { PhoneGlyph(Modifier.size(24.dp)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White.copy(alpha = 0.06f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.06f),
                        focusedTextColor = PulseWhite,
                        unfocusedTextColor = PulseWhite,
                        focusedLabelColor = PulseMuted,
                        unfocusedLabelColor = PulseMuted
                    )
                )
                Spacer(Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF4DE3F5), Color(0xFF1FA8D8))))
                        .clickable(enabled = canSave) {
                            onSave(
                                UserProfile(
                                    displayName = name.trim(),
                                    bloodGroup = blood,
                                    emergencySmsNumber = number.trim()
                                )
                            )
                        }
                        .alpha(if (canSave) 1f else 0.5f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Initialize Offline Cluster", color = PulseDeep, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                Text("No internet needed. No OTP. Data stays on your phone.", color = PulseMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Guest Mode • Offline • Secure", color = PulseCyan, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun PulseLine(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val mid = h * 0.55f
        val path = Path().apply {
            moveTo(0f, mid)
            lineTo(w * 0.30f, mid)
            lineTo(w * 0.38f, mid)
            lineTo(w * 0.42f, mid - h * 0.45f)
            lineTo(w * 0.46f, mid + h * 0.35f)
            lineTo(w * 0.50f, mid)
            lineTo(w * 0.56f, mid - h * 0.25f)
            lineTo(w * 0.60f, mid)
            lineTo(w, mid)
        }
        drawPath(path, PulseCyan.copy(alpha = 0.25f), style = Stroke(width = 12f))
        drawPath(path, PulseCyan, style = Stroke(width = 4f))
    }
}

@Composable
private fun PersonGlyph(modifier: Modifier = Modifier, color: Color = PulseCyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawCircle(color, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.30f), style = Stroke(width = 2.5f))
        drawArc(
            color, startAngle = 180f, sweepAngle = 180f, useCenter = false,
            topLeft = Offset(w * 0.16f, h * 0.52f), size = Size(w * 0.68f, h * 0.62f),
            style = Stroke(width = 2.5f)
        )
    }
}

@Composable
private fun PhoneGlyph(modifier: Modifier = Modifier, color: Color = PulseCyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRoundRect(
            color, topLeft = Offset(w * 0.30f, h * 0.06f), size = Size(w * 0.40f, h * 0.88f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f), style = Stroke(width = 2.5f)
        )
        drawLine(color, Offset(w * 0.43f, h * 0.18f), Offset(w * 0.57f, h * 0.18f), strokeWidth = 2.5f, cap = StrokeCap.Round)
        drawCircle(color, radius = 2f, center = Offset(w * 0.5f, h * 0.84f))
    }
}

@Composable
private fun BloodChip(group: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) PulseCyan else Color.White.copy(alpha = 0.10f))
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            group,
            color = if (selected) PulseDeep else PulseWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}