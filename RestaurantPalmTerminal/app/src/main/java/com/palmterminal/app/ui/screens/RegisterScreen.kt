package com.palmterminal.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.palmterminal.app.ui.theme.AccentCyan
import com.palmterminal.app.ui.theme.BgBottom
import com.palmterminal.app.ui.theme.BgTop

/**
 * Shown the first time a new palm print is scanned. Captures Name + Phone,
 * then hands off to onComplete (which the caller wires to save + proceed to
 * Payment Success).
 */
@Composable
fun RegisterScreen(
    palmId: String,
    onComplete: (name: String, phone: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    val isValid = name.trim().isNotEmpty() && phone.trim().length >= 10

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
            .windowInsetsPadding(WindowInsets.systemBars)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(28.dp))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Welcome! Let's get you set up",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = BgTop
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "First-time palm scan detected. Enter your details once —\nnext time, just scan and go.",
                fontSize = 14.sp,
                color = Color(0xFF64748B)
            )
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { input -> phone = input.filter { it.isDigit() }.take(10) },
                label = { Text("Phone Number") },
                singleLine = true,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(28.dp))

            Button(
                onClick = { onComplete(name.trim(), phone.trim()) },
                enabled = isValid,
                colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Continue", color = BgTop, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
