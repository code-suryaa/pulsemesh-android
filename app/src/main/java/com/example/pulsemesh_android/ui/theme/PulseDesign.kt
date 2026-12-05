package com.example.pulsemesh_android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PulseNavy = Color(0xFF0A1628)
val PulseDeep = Color(0xFF050B18)
val PulseCyan = Color(0xFF35D3E8)
val PulseTeal = Color(0xFF2EC4B6)
val PulseRed = Color(0xFFE84A4A)
val PulseGreen = Color(0xFF2ECC71)
val PulseGold = Color(0xFFD4AE37)
val PulseCardBg = Color(0xFF12233A)
val PulseMuted = Color(0xFF9DB5A8)
val PulseWhite = Color.White
val PulseViolet = Color(0xFF7C5CFF)

val LiquidGlassBrush = Brush.linearGradient(
    listOf(
        Color.White.copy(alpha = 0.30f),
        Color.White.copy(alpha = 0.14f),
        PulseCyan.copy(alpha = 0.08f)
    )
)

val AppBackgroundBrush = Brush.verticalGradient(
    listOf(PulseDeep, PulseNavy, Color(0xFF0B1F2E))
)

@Composable
fun LiquidBackground() {
    Box(modifier = Modifier.fillMaxSize().background(AppBackgroundBrush)) {
        Box(
            modifier = Modifier
                .size(340.dp)
                .offset(x = 200.dp, y = (-90).dp)
                .blur(90.dp)
                .background(PulseCyan.copy(alpha = 0.28f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .offset(x = (-120).dp, y = 520.dp)
                .blur(90.dp)
                .background(PulseTeal.copy(alpha = 0.22f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(260.dp)
                .offset(x = 180.dp, y = 700.dp)
                .blur(100.dp)
                .background(PulseViolet.copy(alpha = 0.16f), CircleShape)
        )
        MeshPattern()
    }
}

@Composable
private fun MeshPattern() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pts = listOf(
            Offset(w * 0.08f, h * 0.12f),
            Offset(w * 0.30f, h * 0.06f),
            Offset(w * 0.62f, h * 0.10f),
            Offset(w * 0.90f, h * 0.08f),
            Offset(w * 0.15f, h * 0.30f),
            Offset(w * 0.45f, h * 0.24f),
            Offset(w * 0.75f, h * 0.28f),
            Offset(w * 0.92f, h * 0.38f),
            Offset(w * 0.06f, h * 0.55f),
            Offset(w * 0.35f, h * 0.48f),
            Offset(w * 0.65f, h * 0.52f),
            Offset(w * 0.88f, h * 0.62f),
            Offset(w * 0.20f, h * 0.78f),
            Offset(w * 0.50f, h * 0.72f),
            Offset(w * 0.80f, h * 0.80f),
            Offset(w * 0.12f, h * 0.92f),
            Offset(w * 0.60f, h * 0.93f)
        )
        val lineColor = PulseCyan.copy(alpha = 0.10f)
        val dotColor = PulseCyan.copy(alpha = 0.20f)
        val maxDistSq = (w * 0.45f) * (w * 0.45f)
        for (i in pts.indices) {
            for (j in i + 1 until pts.size) {
                val dx = pts[i].x - pts[j].x
                val dy = pts[i].y - pts[j].y
                if (dx * dx + dy * dy < maxDistSq) {
                    drawLine(lineColor, pts[i], pts[j], strokeWidth = 1.5f)
                }
            }
        }
        pts.forEach { drawCircle(dotColor, radius = 4f, center = it) }
    }
}

@Composable
fun MeshLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = size.width / 2f
        val pts = listOf(
            Offset(c * 0.45f, c * 0.45f),
            Offset(c * 1.55f, c * 0.35f),
            Offset(c * 1.05f, c * 1.60f),
            Offset(c * 1.75f, c * 1.45f)
        )
        for (i in pts.indices) {
            for (j in i + 1 until pts.size) {
                drawLine(PulseCyan.copy(alpha = 0.7f), pts[i], pts[j], strokeWidth = 2f)
            }
        }
        pts.forEach { drawCircle(PulseCyan, radius = 5f, center = it) }
    }
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .shadow(16.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(LiquidGlassBrush)
            .border(1.5.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
            .padding(18.dp),
        content = content
    )
}

@Composable
fun DarkCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF0D1B2E).copy(alpha = 0.85f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
            .padding(18.dp),
        content = content
    )
}

@Composable
fun StatusChip(label: String, active: Boolean = true) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) Color.White.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.10f))
            .border(
                1.dp,
                if (active) PulseCyan.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.15f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) PulseCyan else PulseMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}