package dev.memlens.desktop

import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

class AdbBridge(private val explicitPath: String? = null) {

    fun resolveAdb(): String? {
        explicitPath?.let { if (File(it).canExecute()) return it }

        val home = System.getProperty("user.home")
        val sdkRoots = listOfNotNull(
            System.getenv("ANDROID_HOME"),
            System.getenv("ANDROID_SDK_ROOT"),
            "$home/Android/Sdk",
            "$home/Library/Android/sdk",
            "$home/AppData/Local/Android/Sdk"
        )
        for (root in sdkRoots) {
            binaryIn(File(root, "platform-tools"))?.let { return it }
        }

        val onPath = System.getenv("PATH")
            ?.split(File.pathSeparator)
            ?.firstNotNullOfOrNull { dir -> binaryIn(File(dir)) }
        if (onPath != null) return onPath

        return null
    }

    fun listDevices(adb: String): List<String> {
        val output = runCommand(listOf(adb, "devices")) ?: return emptyList()
        return output.lineSequence()
            .drop(1)
            .mapNotNull { line ->
                val parts = line.trim().split(Regex("\\s+"))
                if (parts.size >= 2 && parts[1] == "device") parts[0] else null
            }
            .toList()
    }

    fun forward(adb: String, serial: String, hostPort: Int, devicePort: Int): Boolean =
        runCommand(listOf(adb, "-s", serial, "forward", "tcp:$hostPort", "tcp:$devicePort")) != null

    private fun binaryIn(dir: File): String? {
        for (name in listOf("adb", "adb.exe")) {
            val file = File(dir, name)
            if (file.canExecute()) return file.absolutePath
        }
        return null
    }

    private fun runCommand(command: List<String>): String? = try {
        val process = ProcessBuilder(command).redirectErrorStream(true).start()
        val text = process.inputStream.bufferedReader().readText()
        val finished = process.waitFor(COMMAND_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        if (finished && process.exitValue() == 0) text else null
    } catch (e: IOException) {
        null
    }

    private companion object {
        const val COMMAND_TIMEOUT_SECONDS = 10L
    }
}
