package com.avirn.xtm.device

import android.app.ActivityManager
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import java.util.Locale

data class DeviceInfo(
    val manufacturer: String,
    val model: String,
    val androidVersion: String,
    val sdkVersion: Int,
    val kernelVersion: String,
    val securityPatch: String,
    val totalRamGb: String,
    val maxRefreshRate: String
)

object DeviceInfoProvider {

    fun read(context: Context): DeviceInfo {
        val manufacturer = Build.MANUFACTURER
            .replaceFirstChar { it.uppercase(Locale.getDefault()) }

        val model = Build.MODEL
        val androidVersion = Build.VERSION.RELEASE
        val sdkVersion = Build.VERSION.SDK_INT

        val kernelVersion = try {
            System.getProperty("os.version") ?: "Unavailable"
        } catch (_: Exception) {
            "Unavailable"
        }

        val securityPatch = if (Build.VERSION.SECURITY_PATCH.isNullOrBlank()) {
            "Unavailable"
        } else {
            Build.VERSION.SECURITY_PATCH
        }

        val memoryInfo = ActivityManager.MemoryInfo()
        val activityManager =
            context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        activityManager.getMemoryInfo(memoryInfo)

        val totalRamGb = String.format(
            Locale.US,
            "%.1f GB",
            memoryInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        )

        val displayManager =
            context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

        val maxRefreshRate = try {
            displayManager.getDisplay(Display.DEFAULT_DISPLAY)
                ?.supportedModes
                ?.maxOfOrNull { it.refreshRate }
                ?.let { String.format(Locale.US, "%.0f Hz", it) }
                ?: "Unavailable"
        } catch (_: Exception) {
            "Unavailable"
        }

        return DeviceInfo(
            manufacturer = manufacturer,
            model = model,
            androidVersion = androidVersion,
            sdkVersion = sdkVersion,
            kernelVersion = kernelVersion,
            securityPatch = securityPatch,
            totalRamGb = totalRamGb,
            maxRefreshRate = maxRefreshRate
        )
    }
}
