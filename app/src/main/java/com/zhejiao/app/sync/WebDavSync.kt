package com.zhejiao.app.sync

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

data class SyncConfig(
    val account: String,
    val password: String,
    val path: String = "/折角/ledger.json"
)

class WebDavSync {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private fun url(cfg: SyncConfig): String {
        val p = if (cfg.path.startsWith("/")) cfg.path else "/" + cfg.path
        return "https://dav.jianguoyun.com/dav" + p
    }

    private fun auth(cfg: SyncConfig): String {
        val raw = "${cfg.account}:${cfg.password}"
        return "Basic " + Base64.encodeToString(raw.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    suspend fun pull(cfg: SyncConfig): String? = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(url(cfg)).header("Authorization", auth(cfg)).build()
        client.newCall(req).execute().use { resp ->
            if (resp.code == 404) return@use null
            if (!resp.isSuccessful) throw Exception("坚果云读取失败 HTTP ${resp.code}")
            resp.body?.string()
        }
    }

    suspend fun push(cfg: SyncConfig, json: String) = withContext(Dispatchers.IO) {
        val body = json.toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url(url(cfg)).header("Authorization", auth(cfg)).put(body).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw Exception("坚果云写入失败 HTTP ${resp.code}")
        }
    }
}
