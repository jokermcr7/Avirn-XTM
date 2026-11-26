package com.avirn.xtm.root

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

enum class RootStatus {
    AVAILABLE,
    DENIED,
    NOT_INSTALLED,
    TIMEOUT,
    ERROR
}

object RootChecker {

    suspend fun check(): RootStatus = withContext(Dispatchers.IO) {
        var process: Process? = null

        try {
            process = ProcessBuilder("su", "-c", "id")
                .redirectErrorStream(true)
                .start()

            val finished = process.waitFor(30, TimeUnit.SECONDS)

            if (!finished) {
                process.destroyForcibly()
                return@withContext RootStatus.TIMEOUT
            }

            val output = process.inputStream
                .bufferedReader()
                .use { it.readText() }

            if (process.exitValue() == 0 &&
                output.contains("uid=0")) {
                RootStatus.AVAILABLE
            } else {
                RootStatus.DENIED
            }
        } catch (_: java.io.IOException) {
            RootStatus.NOT_INSTALLED
        } catch (_: Exception) {
            RootStatus.ERROR
        } finally {
            process?.destroy()
        }
    }
}
