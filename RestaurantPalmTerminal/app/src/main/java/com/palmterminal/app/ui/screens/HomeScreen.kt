package com.palmterminal.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.palmterminal.app.R
import com.palmterminal.app.palmscan.PalmScanProvider
import com.palmterminal.app.palmscan.PalmScanResult
import com.palmterminal.app.ui.theme.AccentCyan
import com.palmterminal.app.ui.theme.BgBottom
import com.palmterminal.app.ui.theme.BgTop

/**
 * Main / idle screen: UPI QR placeholder on one side, palm-scan illustration
 * and call-to-action on the other. Layout uses weight-based Rows/Columns so
 * it reflows for phones, tablets, and landscape kiosks alike.
 */
@Composable
fun HomeScreen(
    palmScanProvider: PalmScanProvider,
    onNewUser: (palmId: String) -> Unit,
    onKnownUser: (palmId: String) -> Unit,
) {
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isScanning by remember { mutableStateOf(false) }

    fun runScan() {
        isScanning = true
        statusMessage = null
        palmScanProvider.startScan { result ->
            isScanning = false
            when (result) {
                is PalmScanResult.NewUser -> onNewUser(result.palmId)
                is PalmScanResult.KnownUser -> onKnownUser(result.palmId)
                is PalmScanResult.Failed -> statusMessage = "Scan failed: ${result.reason}"
                PalmScanResult.Cancelled -> statusMessage = "Scan cancelled"
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BgTop, BgBottom)))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(24.dp)
        ) {
            val isWide = maxWidth > 600.dp

            val upiCard = @Composable { modifier: Modifier ->
                UpiPlaceholderCard(modifier)
            }
            val palmCard = @Composable { modifier: Modifier ->
                PalmScanCard(
                    modifier = modifier,
                    isScanning = isScanning,
                    statusMessage = statusMessage,
                    onScan = { runScan() }
                )
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    upiCard(Modifier.weight(1f).fillMaxHeight(0.85f))
                    palmCard(Modifier.weight(1f).fillMaxHeight(0.85f))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    palmCard(Modifier.fillMaxWidth().weight(1f, fill = false))
                    upiCard(Modifier.fillMaxWidth().weight(1f, fill = false))
                }
            }
        }
    }
}

@Composable
private fun UpiPlaceholderCard(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Scan to Pay",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = BgTop
        )
        Spacer(Modifier.height(16.dp))
        // Placeholder QR block — swap for a real generated UPI QR
        // (upi://pay?pa=<VPA>&pn=<name>&am=<amount>&cu=INR) when ready.
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .fillMaxWidth(0.8f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF1F5F9)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "UPI QR\n(placeholder)",
                textAlign = TextAlign.Center,
                color = Color(0xFF64748B),
                fontSize = 16.sp
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Or pay with palm scan \u2192",
            color = Color(0xFF64748B),
            fontSize = 14.sp
        )
    }
}

@Composable
private fun PalmScanCard(
    modifier: Modifier = Modifier,
    isScanning: Boolean,
    statusMessage: String?,
    onScan: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(BgBottom)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_palm_scan),
            contentDescription = "Palm scan",
            modifier = Modifier.fillMaxWidth(0.6f).aspectRatio(1f)
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "Place Palm to Pay",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Fast, contactless checkout",
            fontSize = 14.sp,
            color = Color(0xFF94A3B8)
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onScan,
            enabled = !isScanning,
            colors = ButtonDefaults.buttonColors(containerColor = AccentCyan),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.85f).height(52.dp)
        ) {
            Text(if (isScanning) "Scanning..." else "Scan Palm to Pay", color = BgTop, fontWeight = FontWeight.SemiBold)
        }

        statusMessage?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = Color(0xFFF87171), fontSize = 13.sp)
        }
    }
}
