package com.avirn.xtm.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

enum class ShizukuStatus {
    NOT_RUNNING,
    PERMISSION_DENIED,
    AVAILABLE_ROOT,
    AVAILABLE_ADB,
    ERROR
}

object ShizukuChecker {

    fun check(): ShizukuStatus {
        return try {
            if (!Shizuku.pingBinder()) {
                return ShizukuStatus.NOT_RUNNING
            }

            if (Shizuku.isPreV11()) {
                return ShizukuStatus.ERROR
            }

            if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                return ShizukuStatus.PERMISSION_DENIED
            }

            when (Shizuku.getUid()) {
                0 -> ShizukuStatus.AVAILABLE_ROOT
                2000 -> ShizukuStatus.AVAILABLE_ADB
                else -> ShizukuStatus.ERROR
            }
        } catch (_: Exception) {
            ShizukuStatus.ERROR
        }
    }
}
