package com.example.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class FastApiPingResult(
    val reachable: Boolean,
    val statusCode: Int? = null,
    val message: String,
)

class FastApiConnector {
    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    suspend fun pingHealthEndpoint(baseUrl: String): FastApiPingResult = withContext(Dispatchers.IO) {
        val clean = baseUrl.trim().trimEnd('/')
        if (clean.isBlank() || (!clean.startsWith("https://") && !clean.startsWith("http://"))) {
            return@withContext FastApiPingResult(
                reachable = false,
                message = "URL invalide. Utilisez https://votre-serveur-fastapi."
            )
        }
        try {
            val request = Request.Builder()
                .url("$clean/health")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                FastApiPingResult(
                    reachable = response.isSuccessful,
                    statusCode = response.code,
                    message = if (response.isSuccessful) {
                        "Backend FastAPI joignable (HTTP ${response.code})."
                    } else {
                        "Serveur répondu avec HTTP ${response.code}. Vérifiez la route /health."
                    }
                )
            }
        } catch (e: Exception) {
            FastApiPingResult(
                reachable = false,
                message = "Serveur FastAPI inaccessible : ${e.localizedMessage ?: "erreur réseau"}."
            )
        }
    }
}
