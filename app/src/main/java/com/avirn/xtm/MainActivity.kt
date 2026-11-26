package com.avirn.xtm

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.avirn.xtm.device.DeviceInfo
import com.avirn.xtm.device.DeviceInfoProvider
import com.avirn.xtm.games.GameDetector
import rikka.shizuku.Shizuku

private const val REQUEST_CODE = 1001

private val Background = Color(0xFFF3F4F6)
private val Blue = Color(0xFF087FF5)
private val Ink = Color(0xFF171B25)
private val Muted = Color(0xFF737782)
private val DividerColor = Color(0xFFE4E5E8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AvirnCheckScreen()
            }
        }
    }
}

@Composable
private fun AvirnCheckScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current

    var device by remember { mutableStateOf<DeviceInfo?>(null) }
    var game by remember { mutableStateOf("Not checked") }
    var refresh by remember { mutableStateOf("Not checked") }
    var execution by remember { mutableStateOf("Not checked") }
    var shizuku by remember { mutableStateOf("Not checked") }
    var result by remember { mutableStateOf("Ready to check") }
    var checking by remember { mutableStateOf(false) }

    fun runCheck() {
        checking = true
        result = "Checking device compatibility..."

        try {
            device = DeviceInfoProvider.read(context)
            val detected = GameDetector.detect(context)
            game = detected.detectedLabel

            refresh = device?.maxRefreshRate ?: "Unavailable"

            val hasGame =
                detected.freeFireInstalled || detected.freeFireMaxInstalled

            execution = if (Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            ) {
                "Shizuku permission granted"
            } else {
                "Shizuku permission unavailable"
            }

            shizuku = execution

            result = when {
                !hasGame -> "No supported game installed"
                !refresh.contains("Hz") -> "Display information unavailable"
                else -> "Compatibility check completed. FPS unlock capability needs verification."
            }
        } catch (e: Exception) {
            result = "Check failed: ${e.message ?: "Unknown error"}"
        }

        checking = false
    }

    val permissionListener = remember {
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    shizuku = "Permission granted"
                    runCheck()
                } else {
                    shizuku = "Permission denied"
                    result = "Shizuku permission was denied"
                }
            }
        }
    }

    DisposableEffect(Unit) {
        Shizuku.addRequestPermissionResultListener(permissionListener)
        onDispose {
            Shizuku.removeRequestPermissionResultListener(permissionListener)
        }
    }

    LaunchedEffect(Unit) {
        device = DeviceInfoProvider.read(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "➤  Avirn",
                color = Ink,
                fontSize = 27.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Surface(
                color = Color(0xFFE7F1FC),
                shape = RoundedCornerShape(30.dp)
            ) {
                Text(
                    "Ready",
                    color = Blue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(horizontal = 22.dp, vertical = 12.dp)) {
                DeviceRow("▣", "Device model",
                    device?.let { "${it.manufacturer} ${it.model}" } ?: "Loading...")
                DeviceRow("▤", "Display refresh rate",
                    device?.maxRefreshRate ?: "Not checked")
                DeviceRow("🎮", "Game", game)
                DeviceRow("⌘", "Execution method", execution)
                DeviceRow("▱", "Android version",
                    device?.let { "Android ${it.androidVersion}" } ?: "Loading...")
                DeviceRow("▣", "Kernel version",
                    device?.kernelVersion ?: "Loading...")
                DeviceRow("⬡", "Security patch",
                    device?.securityPatch ?: "Loading...", last = true)
            }
        }

        Spacer(Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(22.dp)) {
                Text(
                    "Compatibility Check",
                    color = Ink,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "Verify device and game compatibility before enabling supported frame-rate settings.",
                    color = Color(0xFF454A55),
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )

                Spacer(Modifier.height(18.dp))

                Surface(
                    color = Color(0xFFFFF8E8),
                    shape = RoundedCornerShape(17.dp)
                ) {
                    Row(
                        Modifier.padding(15.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            "!",
                            color = Color(0xFFC27A13),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(13.dp))
                        Column {
                            Text(
                                "Before you check",
                                color = Ink,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                "Shizuku must be running. If permission is not granted, Avirn will request it.",
                                color = Color(0xFF55545A),
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (!Shizuku.pingBinder()) {
                            shizuku = "Shizuku is not running"
                            result = "Start Shizuku and try again"
                        } else if (
                            Shizuku.checkSelfPermission() ==
                            PackageManager.PERMISSION_GRANTED
                        ) {
                            shizuku = "Permission granted"
                            runCheck()
                        } else {
                            try {
                                Shizuku.requestPermission(REQUEST_CODE)
                            } catch (e: Exception) {
                                result = "Permission request failed: ${e.message}"
                            }
                        }
                    },
                    enabled = !checking,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Blue)
                ) {
                    Text(
                        if (checking) "Checking..." else "Check",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    result,
                    color = Ink,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            "AVIRN XTM • INDEPENDENT PROJECT",
            color = Muted,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun DeviceRow(
    icon: String,
    title: String,
    value: String,
    last: Boolean = false
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, color = Ink, fontSize = 25.sp)
            Spacer(Modifier.width(20.dp))
            Column {
                Text(
                    title,
                    color = Ink,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    value,
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 19.sp
                )
            }
        }
        if (!last) {
            HorizontalDivider(color = DividerColor)
        }
    }
}
