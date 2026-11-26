package com.avirn.xtm.games

import android.content.Context

data class GameInfo(
    val freeFireInstalled: Boolean,
    val freeFireMaxInstalled: Boolean
) {
    val detectedLabel: String
        get() = when {
            freeFireInstalled && freeFireMaxInstalled -> "Free Fire • Free Fire MAX"
            freeFireInstalled -> "Free Fire"
            freeFireMaxInstalled -> "Free Fire MAX"
            else -> "No supported game found"
        }
}

object GameDetector {
    fun detect(context: Context): GameInfo {
        val packageManager = context.packageManager

        fun isInstalled(packageName: String): Boolean {
            return try {
                packageManager.getPackageInfo(packageName, 0)
                true
            } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
                false
            } catch (_: Exception) {
                false
            }
        }

        return GameInfo(
            freeFireInstalled = isInstalled("com.dts.freefireth"),
            freeFireMaxInstalled = isInstalled("com.dts.freefiremax")
        )
    }
}
