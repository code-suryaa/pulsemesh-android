package com.example.pulsemesh_android.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val PulseBg = Color(0xFF050816)
val PulseCard = Color(0xFF0F172A)
val PulseCyan = Color(0xFF06B6D4)
val PulseRed = Color(0xFFEF4444)
val PulseGreen = Color(0xFF22C55E)
val PulseAmber = Color(0xFFF59E0B)
val PulseMuted = Color(0xFF9CA3AF)

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.07f), RoundedCornerShape(20.dp))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(20.dp)),
        content = content
    )
}

@Composable
fun PulseLogo(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )
    Box(modifier = modifier.size(110.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(110.dp)
                .graphicsLayer {
                    scaleX = 1f + progress * 0.5f
                    scaleY = 1f + progress * 0.5f
                    alpha = 1f - progress
                }
                .border(2.dp, PulseCyan, CircleShape)
        )
        Box(
            modifier = Modifier
                .size(84.dp)
                .background(PulseCyan.copy(alpha = 0.15f), CircleShape)
                .border(1.dp, PulseCyan.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("P", color = PulseCyan, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PulseDot(color: Color = PulseGreen) {
    val transition = rememberInfiniteTransition(label = "dot")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )
    Box(
        modifier = Modifier
            .size(10.dp)
            .graphicsLayer { this.alpha = alpha }
            .background(color, CircleShape)
    )
}