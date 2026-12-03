package com.darkgptxt.app.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object ApiClient {
    // Replace with your deployed HTTPS backend. Keep HTTPS enabled.
    private const val BASE_URL = "https://YOUR_API_DOMAIN.example"
    private val client = OkHttpClient.Builder()
        .callTimeout(90, TimeUnit.SECONDS).build()

    fun chat(message: String): String {
        val json = JSONObject().put("message", message)
        val body = json.toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url("$BASE_URL/v1/chat")
            .post(body)
            .build()
        client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) error("Server error ${response.code}: $raw")
            return JSONObject(raw).optString("reply", "No response")
        }
    }
}
