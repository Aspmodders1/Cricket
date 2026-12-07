package com.example.data

import com.example.model.ApiConnectionStatus
import com.example.model.CricketMatch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AdminApiTester {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    data class GeminiTestResult(
        val status: ApiConnectionStatus,
        val tipText: String,
        val message: String
    )

    data class FeedTestResult(
        val status: ApiConnectionStatus,
        val message: String
    )

    suspend fun testGeminiKey(apiKey: String, match: CricketMatch?): GeminiTestResult =
        withContext(Dispatchers.IO) {
            val trimmed = apiKey.trim()
            val fallbackTip = buildDemoTip(match)
            if (!trimmed.startsWith("AIza")) {
                return@withContext GeminiTestResult(
                    status = ApiConnectionStatus.DEMO_MODE,
                    tipText = fallbackTip,
                    message = if (trimmed.isEmpty()) {
                        "No key entered — running in Demo / Simulation Mode."
                    } else {
                        "Key doesn't start with AIza — using Demo / Simulation Mode."
                    }
                )
            }

            try {
                val matchTitle = match?.title ?: "IND vs AUS 3rd T20I"
                val pitch = match?.pitchNote ?: "Batting Friendly"
                val prompt = "Give one crisp 18-word T20 fantasy cricket tip for $matchTitle ($pitch). No markdown."

                val bodyJson = JSONObject().apply {
                    put("contents", JSONArray().apply {
                        put(JSONObject().apply {
                            put("parts", JSONArray().apply {
                                put(JSONObject().apply { put("text", prompt) })
                            })
                        })
                    })
                }
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$trimmed")
                    .post(bodyJson.toString().toRequestBody("application/json".toMediaType()))
                    .build()

                client.newCall(request).execute().use { response ->
                    val raw = response.body?.string().orEmpty()
                    if (response.isSuccessful) {
                        val text = parseGeminiResponse(raw).ifBlank { fallbackTip }
                        GeminiTestResult(
                            status = ApiConnectionStatus.CONNECTED_LIVE,
                            tipText = text,
                            message = "Connected (Live Gemini 2.5 Flash)"
                        )
                    } else {
                        GeminiTestResult(
                            status = ApiConnectionStatus.ERROR_FALLBACK,
                            tipText = fallbackTip,
                            message = "HTTP ${response.code} — fell back to Demo Mode."
                        )
                    }
                }
            } catch (e: Exception) {
                GeminiTestResult(
                    status = ApiConnectionStatus.ERROR_FALLBACK,
                    tipText = fallbackTip,
                    message = "Network unavailable — fell back to Demo Mode."
                )
            }
        }

    suspend fun testCricketFeed(apiKey: String, endpointUrl: String): FeedTestResult =
        withContext(Dispatchers.IO) {
            val url = endpointUrl.trim()
            val key = apiKey.trim()
            if (url.isEmpty() || (!url.startsWith("https://") && !url.startsWith("http://"))) {
                return@withContext FeedTestResult(
                    status = ApiConnectionStatus.DEMO_MODE,
                    message = "Saved. Using local Demo Live Match Engine."
                )
            }
            try {
                val builder = Request.Builder().url(url).get()
                if (key.isNotEmpty()) {
                    builder.addHeader("x-api-key", key)
                }
                client.newCall(builder.build()).execute().use { response ->
                    if (response.isSuccessful) {
                        FeedTestResult(
                            status = ApiConnectionStatus.CONNECTED_LIVE,
                            message = "Feed Connected (HTTP ${response.code})"
                        )
                    } else {
                        FeedTestResult(
                            status = ApiConnectionStatus.ERROR_FALLBACK,
                            message = "Feed HTTP ${response.code} — Demo Engine active."
                        )
                    }
                }
            } catch (_: Exception) {
                FeedTestResult(
                    status = ApiConnectionStatus.ERROR_FALLBACK,
                    message = "Endpoint unreachable — Demo Engine active."
                )
            }
        }

    private fun parseGeminiResponse(rawJson: String): String {
        return try {
            val root = JSONObject(rawJson)
            val candidates = root.optJSONArray("candidates") ?: return ""
            val first = candidates.optJSONObject(0) ?: return ""
            val content = first.optJSONObject("content") ?: return ""
            val parts = content.optJSONArray("parts") ?: return ""
            parts.optJSONObject(0)?.optString("text", "")?.trim().orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    fun buildDemoTip(match: CricketMatch?): String {
        return if (match != null) {
            "On ${match.venue}'s ${match.pitchNote.lowercase()} surface, pair an aggressive top-order batter (C) with a death-over specialist (VC)."
        } else {
            "Stack top-order powerplay hitters with 2 death-over bowlers for maximum over-by-over upside."
        }
    }
}
