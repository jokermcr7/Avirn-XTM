package com.avirn.xtm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.avirn.xtm.device.DeviceInfo
import com.avirn.xtm.device.DeviceInfoProvider
import com.avirn.xtm.games.GameDetector
import com.avirn.xtm.root.RootChecker
import com.avirn.xtm.root.RootStatus
import com.avirn.xtm.shizuku.ShizukuChecker
import com.avirn.xtm.shizuku.ShizukuStatus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF080B14)
private val Panel = Color(0xFF121827)
private val Blue = Color(0xFF54C8FF)
private val Purple = Color(0xFF9B83FF)
private val Muted = Color(0xFF8994A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                AvirnDashboard()
            }
        }
    }
}

@Composable
fun AvirnDashboard() {
    val context = LocalContext.current
    val deviceInfo = remember { mutableStateOf<DeviceInfo?>(null) }
    val gameLabel = remember { mutableStateOf("Detecting games...") }
    val rootLabel = remember { mutableStateOf("Checking...") }
    val shizukuLabel = remember { mutableStateOf("Checking...") }

    LaunchedEffect(Unit) {
        deviceInfo.value = DeviceInfoProvider.read(context)
        gameLabel.value = GameDetector.detect(context).detectedLabel

        rootLabel.value = when (RootChecker.check()) {
            RootStatus.AVAILABLE -> "Available"
            RootStatus.DENIED -> "Permission denied"
            RootStatus.NOT_INSTALLED -> "SU not found"
            RootStatus.TIMEOUT -> "Timed out"
            RootStatus.ERROR -> "Check failed"
        }

        shizukuLabel.value = when (ShizukuChecker.check()) {
            ShizukuStatus.NOT_RUNNING -> "Not running"
            ShizukuStatus.PERMISSION_DENIED -> "Permission required"
            ShizukuStatus.AVAILABLE_ROOT -> "Available (Root)"
            ShizukuStatus.AVAILABLE_ADB -> "Available (ADB)"
            ShizukuStatus.ERROR -> "Check failed"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AVIRN",
                    color = Color.White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Text(
                    text = "XTM PERFORMANCE CENTER",
                    color = Blue,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
            }

            Surface(
                color = Color(0xFF17283A),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = "V1.0.0",
                    color = Blue,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(
                        horizontal = 13.dp,
                        vertical = 8.dp
                    )
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = "DEVICE OVERVIEW",
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = deviceInfo.value?.let { "${it.manufacturer} ${it.model}" } ?: "Loading device...",
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = deviceInfo.value?.let { "Android ${it.androidVersion} • SDK ${it.sdkVersion}" } ?: "Reading Android information...",
                    color = Muted,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = deviceInfo.value?.let { "Kernel ${it.kernelVersion} • Patch ${it.securityPatch}" } ?: "",
                    color = Muted,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    InfoValue("MEMORY", deviceInfo.value?.totalRamGb ?: "—")
                    InfoValue("ACCESS", rootLabel.value)
                    InfoValue("DISPLAY", deviceInfo.value?.maxRefreshRate ?: "—")
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "DETECTED GAMES",
                    color = Blue,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = gameLabel.value,
                    color = Color.White,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = "ACCESS MANAGER",
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccessCard(
                title = "ROOT ACCESS",
                subtitle = rootLabel.value,
                accent = Blue,
                modifier = Modifier.weight(1f)
            )
            AccessCard(
                title = "SHIZUKU",
                subtitle = shizukuLabel.value,
                accent = Purple,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(25.dp))

        Text(
            text = "GAMING TOOLS",
            color = Muted,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        Spacer(Modifier.height(12.dp))

        ToolCard(
            title = "Game Detection",
            subtitle = "Find supported games installed on your device",
            accent = Blue
        )

        ToolCard(
            title = "Performance Profiles",
            subtitle = "Manage safe and reversible device settings",
            accent = Purple
        )

        ToolCard(
            title = "Device Diagnostics",
            subtitle = "Inspect system information and capabilities",
            accent = Blue
        )

        Spacer(Modifier.height(25.dp))

        Text(
            text = "AVIRN XTM  •  INDEPENDENT PROJECT",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun InfoValue(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = Muted,
            fontSize = 9.sp,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AccessCard(
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(15.dp)) {
            Box(
                Modifier
                    .size(9.dp)
                    .background(accent, RoundedCornerShape(50))
            )
            Spacer(Modifier.height(13.dp))
            Text(
                text = title,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(5.dp))
            Text(
                text = subtitle,
                color = Muted,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun ToolCard(
    title: String,
    subtitle: String,
    accent: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(17.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(4.dp, 38.dp)
                    .background(accent, RoundedCornerShape(5.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}
