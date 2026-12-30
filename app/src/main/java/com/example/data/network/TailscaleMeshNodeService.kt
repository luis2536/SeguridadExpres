package com.example.data.network

import android.content.Context
import com.example.data.security.KeystoreCryptoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.SocketException
import java.util.concurrent.TimeUnit

data class TailscaleNodeState(
    val isPrincipalServerRunning: Boolean = false,
    val localBindIp: String = "127.0.0.1",
    val targetPrincipalHost: String = "100.64.0.10:8765",
    val lastSyncMessage: String = "Modo Local-First listo",
    val packetsReceived: Int = 0,
    val packetsSent: Int = 0
)

object TailscaleMeshNodeService {
    private const val PREF_TARGET_HOST = "tailscale_principal_host"
    private const val PREF_NODE_TOKEN = "tailscale_mesh_token"
    private const val DEFAULT_PORT = 8765

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var serverJob: Job? = null
    private var serverSocket: ServerSocket? = null

    private val _nodeState = MutableStateFlow(TailscaleNodeState())
    val nodeState: StateFlow<TailscaleNodeState> = _nodeState.asStateFlow()

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .build()

    fun loadConfig(context: Context) {
        val savedHost = KeystoreCryptoManager.readSecret(context, PREF_TARGET_HOST)
            .ifBlank { "100.64.0.10:$DEFAULT_PORT" }
        val localIp = detectLocalOrTailscaleIp()
        _nodeState.value = _nodeState.value.copy(
            localBindIp = localIp,
            targetPrincipalHost = savedHost
        )
    }

    fun updateTargetHost(context: Context, hostPort: String, sharedToken: String) {
        val cleanHost = hostPort.trim().ifBlank { "100.64.0.10:$DEFAULT_PORT" }
        KeystoreCryptoManager.saveSecret(context, PREF_TARGET_HOST, cleanHost)
        if (sharedToken.isNotBlank()) {
            KeystoreCryptoManager.saveSecret(context, PREF_NODE_TOKEN, sharedToken.trim())
        }
        _nodeState.value = _nodeState.value.copy(
            targetPrincipalHost = cleanHost,
            lastSyncMessage = "Nodo principal configurado: $cleanHost"
        )
    }

    fun startPrincipalNodeServer(
        context: Context,
        port: Int = DEFAULT_PORT,
        onPayloadReceived: (String) -> Unit
    ) {
        if (serverJob?.isActive == true) return
        val expectedToken = KeystoreCryptoManager.readSecret(context, PREF_NODE_TOKEN)
        serverJob = scope.launch {
            try {
                val socket = ServerSocket(port)
                serverSocket = socket
                val localIp = detectLocalOrTailscaleIp()
                _nodeState.value = _nodeState.value.copy(
                    isPrincipalServerRunning = true,
                    localBindIp = localIp,
                    lastSyncMessage = "Nodo Principal Lince 1 escuchando en $localIp:$port"
                )
                while (isActive && !socket.isClosed) {
                    val client = try {
                        socket.accept()
                    } catch (_: SocketException) {
                        break
                    }
                    launch {
                        client.use { conn ->
                            val reader = BufferedReader(InputStreamReader(conn.getInputStream()))
                            val requestLine = reader.readLine() ?: return@use
                            var contentLength = 0
                            var providedToken = ""
                            while (true) {
                                val header = reader.readLine() ?: break
                                if (header.isEmpty()) break
                                val lower = header.lowercase()
                                if (lower.startsWith("content-length:")) {
                                    contentLength = header.substringAfter(":").trim().toIntOrNull() ?: 0
                                }
                                if (lower.startsWith("x-friocarnes-token:")) {
                                    providedToken = header.substringAfter(":").trim()
                                }
                            }
                            val bodyChars = if (contentLength > 0 && contentLength < 1_000_000) {
                                CharArray(contentLength).also { buf ->
                                    var readTotal = 0
                                    while (readTotal < contentLength) {
                                        val r = reader.read(buf, readTotal, contentLength - readTotal)
                                        if (r <= 0) break
                                        readTotal += r
                                    }
                                }
                            } else CharArray(0)
                            val body = String(bodyChars)

                            val out = PrintWriter(conn.getOutputStream(), true)
                            if (expectedToken.isNotBlank() && providedToken != expectedToken) {
                                val err = """{"status":"UNAUTHORIZED","node":"LINCE_1"}"""
                                out.print("HTTP/1.1 401 Unauthorized\r\nContent-Type: application/json\r\nContent-Length: ${err.length}\r\n\r\n$err")
                                out.flush()
                                return@use
                            }

                            if (requestLine.startsWith("POST /sync") && body.isNotBlank()) {
                                onPayloadReceived(body)
                                _nodeState.value = _nodeState.value.copy(
                                    packetsReceived = _nodeState.value.packetsReceived + 1,
                                    lastSyncMessage = "Paquete recibido en Nodo Principal Lince 1"
                                )
                            }
                            val resp = """{"status":"ACK","authority":"LINCE_1_MASTER","timestamp":${System.currentTimeMillis()}}"""
                            out.print("HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${resp.length}\r\n\r\n$resp")
                            out.flush()
                        }
                    }
                }
            } catch (e: Exception) {
                _nodeState.value = _nodeState.value.copy(
                    isPrincipalServerRunning = false,
                    lastSyncMessage = "Error Nodo Principal: ${e.localizedMessage ?: "puerto ocupado"}"
                )
            }
        }
    }

    fun stopPrincipalNodeServer() {
        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }
        serverSocket = null
        serverJob?.cancel()
        serverJob = null
        _nodeState.value = _nodeState.value.copy(
            isPrincipalServerRunning = false,
            lastSyncMessage = "Nodo Principal detenido"
        )
    }

    suspend fun pushSyncBundle(
        context: Context,
        bundleJson: JSONObject
    ): Result<String> = withContext(Dispatchers.IO) {
        val target = _nodeState.value.targetPrincipalHost
        val token = KeystoreCryptoManager.readSecret(context, PREF_NODE_TOKEN)
        val url = if (target.startsWith("http://") || target.startsWith("https://")) {
            "$target/sync"
        } else {
            "http://$target/sync"
        }
        val body = bundleJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val reqBuilder = Request.Builder().url(url).post(body)
        if (token.isNotBlank()) {
            reqBuilder.addHeader("X-FrioCarnes-Token", token)
        }
        try {
            httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.isSuccessful) {
                    _nodeState.value = _nodeState.value.copy(
                        packetsSent = _nodeState.value.packetsSent + 1,
                        lastSyncMessage = "Sincronizado con Nodo Principal ($target)"
                    )
                    Result.success("Sincronización Tailscale completada (${resp.code})")
                } else {
                    val msg = "Rechazo de Nodo Principal: HTTP ${resp.code}"
                    _nodeState.value = _nodeState.value.copy(lastSyncMessage = msg)
                    Result.failure(IllegalStateException(msg))
                }
            }
        } catch (e: Exception) {
            val msg = "Cola Local-First retenida (nodo $target no alcanzable): ${e.localizedMessage ?: "offline"}"
            _nodeState.value = _nodeState.value.copy(lastSyncMessage = msg)
            Result.failure(e)
        }
    }

    private fun detectLocalOrTailscaleIp(): String {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces()?.toList().orEmpty()
            val addrs = interfaces.flatMap { it.inetAddresses.toList() }
                .filterIsInstance<Inet4Address>()
                .filter { !it.isLoopbackAddress }
            // Prefer Tailscale CGNAT range 100.64.0.0/10
            val tailscaleAddr = addrs.firstOrNull { it.hostAddress?.startsWith("100.") == true }
            (tailscaleAddr ?: addrs.firstOrNull())?.hostAddress ?: "127.0.0.1"
        } catch (_: Exception) {
            "127.0.0.1"
        }
    }
}
