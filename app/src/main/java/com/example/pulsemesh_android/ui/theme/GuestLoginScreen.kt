package com.example.pulsemesh_android.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GuestLoginScreen(
    onLogin: (displayName: String, emergencyNumber: String, bloodGroup: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    fun normalizeNumber(input: String): String? {
        val digits = input.filter { it.isDigit() }
        val cleaned = when {
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            else -> digits
        }
        if (cleaned.length != 10) return null
        if (cleaned[0] !in '6'..'9') return null
        return "+91$cleaned"
    }

    val bloodGroups = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF050816), Color(0xFF0B1120), Color(0xFF0E1B2E))))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))
        PulseLogo()
        Spacer(Modifier.height(12.dp))
        Text("PULSEMESH", color = PulseCyan, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Offline-First Emergency Mesh", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(
            "0 KB internet  •  No OTP  •  No account",
            color = PulseMuted, fontSize = 13.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 2 }
        ) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Guest Login", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Enter once. Your details stay on this phone only.", color = PulseMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        placeholder = { Text("e.g. Surya") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PulseCyan, unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = PulseCyan, unfocusedLabelColor = PulseMuted,
                            cursorColor = PulseCyan
                        )
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = number,
                        onValueChange = { number = it },
                        label = { Text("Emergency Number (Family)") },
                        placeholder = { Text("10-digit mobile number") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedBorderColor = PulseCyan, unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = PulseCyan, unfocusedLabelColor = PulseMuted,
                            cursorColor = PulseCyan
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("This is the family number your SOS will reach. Do not enter your own phone number.", color = PulseMuted, fontSize = 12.sp)
                    Spacer(Modifier.height(20.dp))

                    Text("Blood Group (Optional)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        bloodGroups.take(4).forEach { group ->
                            Button(
                                onClick = { bloodGroup = if (bloodGroup == group) "" else group },
                                modifier = Modifier.weight(1f).padding(end = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (bloodGroup == group) PulseCyan else Color(0xFF1F2937),
                                    contentColor = if (bloodGroup == group) Color.Black else Color.White
                                )
                            ) { Text(group, fontSize = 13.sp) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        bloodGroups.drop(4).forEach { group ->
                            Button(
                                onClick = { bloodGroup = if (bloodGroup == group) "" else group },
                                modifier = Modifier.weight(1f).padding(end = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (bloodGroup == group) PulseCyan else Color(0xFF1F2937),
                                    contentColor = if (bloodGroup == group) Color.Black else Color.White
                                )
                            ) { Text(group, fontSize = 13.sp) }
                        }
                    }
                    if (error != null) {
                        Spacer(Modifier.height(16.dp))
                        Text(error!!, color = PulseRed, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            if (name.trim().length < 2) { error = "Enter your name"; return@Button }
                            val normalized = normalizeNumber(number)
                            if (normalized == null) { error = "Enter a valid 10-digit mobile number"; return@Button }
                            error = null
                            onLogin(name.trim(), normalized, bloodGroup)
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PulseCyan, contentColor = Color.Black)
                    ) { Text("INITIALIZE OFFLINE CLUSTER →", fontWeight = FontWeight.Bold, fontSize = 15.sp) }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("No server, no OTP. Bluetooth + Wi-Fi Direct se phone-to-phone mesh banta hai.", color = PulseMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(32.dp))
    }
}