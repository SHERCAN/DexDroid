package com.dexdroid.desktop.desktop

import android.content.Context
import android.content.Intent
import android.os.Build
import java.io.IOException
import java.net.ConnectException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * FASE D1 — Control del escritorio Debian/Termux.
 *
 * Envía comandos a Termux vía RunCommandService (extras tipados, sin shells
 * intermedios) y verifica el estado REAL del escritorio con un probe TCP al
 * puerto VNC leyendo el banner RFB; nunca por el output del comando.
 */
class DesktopManager(private val context: Context) {

    data class ProbeResult(
        val running: Boolean,
        val banner: String? = null,
        val detail: String? = null
    )

    fun isTermuxInstalled(): Boolean = try {
        context.packageManager.getPackageInfo(TERMUX_PACKAGE, 0)
        true
    } catch (e: Exception) {
        false
    }

    /**
     * Envía un comando a Termux. Devuelve null si se envió OK o un mensaje
     * accionable en caso contrario. startForegroundService es válido siempre
     * y necesario si el remitente está en segundo plano (Android 12+).
     */
    fun send(command: String): String? {
        if (!isTermuxInstalled()) {
            return "Termux no está instalado"
        }
        return try {
            val intent = Intent(RUN_COMMAND_ACTION).apply {
                setClassName(TERMUX_PACKAGE, RUN_COMMAND_SERVICE)
                putExtra(EXTRA_PATH, TERMUX_BASH)
                putExtra(EXTRA_ARGUMENTS, arrayOf("-c", command))
                putExtra(EXTRA_WORKDIR, TERMUX_HOME)
                putExtra(EXTRA_BACKGROUND, true)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            null
        } catch (e: SecurityException) {
            "Permiso RUN_COMMAND denegado: reinstala DexDroid para que aplique el nuevo permiso."
        } catch (e: Exception) {
            "No se pudo enviar el comando a Termux: ${e.message}"
        }
    }

    fun startDesktop(): String? = send(START_DESKTOP_COMMAND)

    fun stopDesktop(): String? = send(STOP_DESKTOP_COMMAND)

    /** Cambia RES en desktop.conf y reinicia el escritorio (se usará en FASE D3). */
    fun setResolution(resolution: String): String? =
        send(
            "sed -i 's/^RES=.*/RES=$resolution/' $DEBIAN_CONF && " +
                "$STOP_SCRIPT >/dev/null 2>&1; sleep 1; " +
                "setsid nohup proot-distro login debian -- $START_SCRIPT >/dev/null 2>&1 &"
        )

    /**
     * Probe TCP a 127.0.0.1:5900 con timeout corto; un socket que responde con
     * banner "RFB xxx.yyy" confirma x11vnc vivo. Corre en Dispatchers.IO.
     */
    suspend fun probe(port: Int = VNC_PORT, timeoutMs: Int = PROBE_TIMEOUT_MS): ProbeResult =
        withContext(Dispatchers.IO) {
            try {
                Socket().use { socket ->
                    try {
                        socket.connect(InetSocketAddress(LOOPBACK, port), timeoutMs)
                    } catch (e: SocketTimeoutException) {
                        return@withContext ProbeResult(false, detail = "Timeout de conexión")
                    } catch (e: ConnectException) {
                        return@withContext ProbeResult(false, detail = "Conexión rechazada")
                    }
                    socket.soTimeout = timeoutMs
                    val buffer = ByteArray(12)
                    val read = try {
                        socket.getInputStream().read(buffer)
                    } catch (e: SocketTimeoutException) {
                        return@withContext ProbeResult(false, detail = "Conectado pero sin banner")
                    }
                    val banner = if (read > 0) String(buffer, 0, read).trim() else ""
                    ProbeResult(running = banner.startsWith("RFB"), banner = banner.ifEmpty { null })
                }
            } catch (e: IOException) {
                ProbeResult(running = false, detail = e.message)
            }
        }

    companion object {
        const val TERMUX_PACKAGE = "com.termux"
        const val RUN_COMMAND_ACTION = "com.termux.RUN_COMMAND"
        const val RUN_COMMAND_SERVICE = "com.termux.app.RunCommandService"
        const val EXTRA_PATH = "com.termux.RUN_COMMAND_PATH"
        const val EXTRA_ARGUMENTS = "com.termux.RUN_COMMAND_ARGUMENTS"
        const val EXTRA_WORKDIR = "com.termux.RUN_COMMAND_WORKDIR"
        const val EXTRA_BACKGROUND = "com.termux.RUN_COMMAND_BACKGROUND"
        const val TERMUX_BASH = "/data/data/com.termux/files/usr/bin/bash"
        const val TERMUX_HOME = "/data/data/com.termux/files/home"
        const val DEBIAN_CONF = "/root/desktop.conf"
        const val START_SCRIPT = "/root/start-desktop.sh"
        const val STOP_SCRIPT = "/root/stop-desktop.sh"
        const val VNC_PORT = 5900
        const val PROBE_TIMEOUT_MS = 2000
        const val LOOPBACK = "127.0.0.1"

        const val START_DESKTOP_COMMAND =
            "setsid nohup proot-distro login debian -- $START_SCRIPT >/dev/null 2>&1 &"
        const val STOP_DESKTOP_COMMAND = STOP_SCRIPT
    }
}
