package com.example.data

import android.content.Context
import android.util.Log
import com.example.BuildConfig
import com.example.data.security.KeystoreCryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CertificatePinner
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLPeerUnverifiedException

object AIService {
    private const val VAULT_KEY_GEMINI = "vault_custom_gemini_api_key"
    private const val MODEL_NAME = "gemini-2.5-flash"

    private val certificatePinner = CertificatePinner.Builder()
        .add("generativelanguage.googleapis.com", "sha256/Ko8tivDrEjiY90yGasP6ZpBU4jwXvHqVvQI0GS3GNnM=")
        .add("generativelanguage.googleapis.com", "sha256/hxqRlPTu1bMS/0DITB1SSu0vd4u/8l8TjPgfaAp63Gc=")
        .add("generativelanguage.googleapis.com", "sha256/8Rw90Ej3Ttt8RRkrg+WYDS9n7yX3zPeO2lzSR7pXwG8=")
        .add("generativelanguage.googleapis.com", "sha256/r/mIkG3eEpVdm+u/ko/cwxzOMo1bk4TyHIlByibiA5E=")
        .add("generativelanguage.googleapis.com", "sha256/CLOmM1/OXvSPjw5UOYbAf9GKOxImEp9hhku9W90fHMk=")
        .build()

    private val client = OkHttpClient.Builder()
        .certificatePinner(certificatePinner)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    fun saveCustomApiKey(context: Context, key: String) {
        KeystoreCryptoManager.saveSecret(context, VAULT_KEY_GEMINI, key.trim())
    }

    fun hasCustomApiKey(context: Context): Boolean {
        return KeystoreCryptoManager.readSecret(context, VAULT_KEY_GEMINI).isNotBlank()
    }

    fun resolveEffectiveApiKey(context: Context): String {
        val custom = KeystoreCryptoManager.readSecret(context, VAULT_KEY_GEMINI)
        if (custom.isNotBlank()) return custom
        val buildKey = BuildConfig.GEMINI_API_KEY
        return if (buildKey.isNotBlank() && buildKey != "MY_GEMINI_API_KEY") buildKey else ""
    }

    suspend fun getDiagnostics(
        context: Context,
        operationalSnapshot: String,
        systemLogs: List<String>,
        operatorPrompt: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = resolveEffectiveApiKey(context)
        if (apiKey.isEmpty()) {
            return@withContext "API Key de Gemini no configurada. Configure GEMINI_API_KEY en el panel de Secretos de AI Studio o ingrésela cifrada en el módulo Gemini AI de esta app."
        }

        val prompt = """
            Eres el Núcleo Cognitivo de Seguridad Física y Control de Pérdidas para Embutidos Frío Carnes, C.A. (RIF J-30788196-8, Zona Industrial Santa Cruz, Aragua).
            Supervisas operaciones de Lince 1 (Juana Rabanales), Lince 2, PCP (Cárnico, Despacho, Recorrida) y Seguridad Externa Segumax (Alfa 1, Auxiliar, Motorista, Omega 2, Omega 3).
            
            ESTADO OPERATIVO ACTUAL:
            $operationalSnapshot
            
            BITÁCORA RECIENTE (SHA-256):
            ${systemLogs.take(15).joinToString("\n")}
            
            CONSULTA DEL OPERADOR:
            $operatorPrompt
            
            Responde en español latinoamericano técnico, conciso y accionable con:
            1. DIAGNÓSTICO DE RIESGOS Y CONTROL DE PÉRDIDAS (Despachos, SADA, Cestas, Precintos, Flota).
            2. PREDICCIÓN DE FALLAS TÉCNICAS / OPERATIVAS (Room Local-First, Red Tailscale, Cámaras CECOM, Accesos).
            3. ACCIONES INMEDIATAS POR PUESTO (Lince 1/2, PCP, Alfa 1, Omega 2/3).
        """.trimIndent()

        val payload = JSONObject().apply {
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
        }

        val requestBody = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent?key=$apiKey"
        val request = Request.Builder().url(url).post(requestBody).build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string().orEmpty()
                    Log.e("AIService", "Gemini API Error ${response.code}: $errBody")
                    return@withContext "Error HTTP ${response.code} al consultar Gemini. Verifique conectividad e integridad de la API Key."
                }
                val body = response.body?.string() ?: return@withContext "Respuesta vacía del servidor Gemini."
                val root = JSONObject(body)
                root.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
            }
        } catch (e: SSLPeerUnverifiedException) {
            Log.e("AIService", "Certificate pinning failure", e)
            "BLOQUEO ZERO-TRUST: El certificado TLS del servidor no coincide con el pin de Google Trust Services."
        } catch (e: Exception) {
            Log.e("AIService", "Exception calling Gemini", e)
            "Modo Local-First activo (sin enlace a Gemini): ${e.localizedMessage ?: "error de red"}."
        }
    }
}
