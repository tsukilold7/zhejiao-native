package com.zhejiao.app.sync

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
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

    private fun base(): HttpUrl = "https://dav.jianguoyun.com/dav".toHttpUrl()

    private fun fileUrl(cfg: SyncConfig): HttpUrl {
        val b = base().newBuilder()
        cfg.path.trim('/').split('/').filter { it.isNotBlank() }.forEach { b.addPathSegment(it) }
        return b.build()
    }

    private fun parentUrls(cfg: SyncConfig): List<HttpUrl> {
        val segs = cfg.path.trim('/').split('/').filter { it.isNotBlank() }.dropLast(1)
        val out = ArrayList<HttpUrl>()
        val b = base().newBuilder()
        for (s in segs) { b.addPathSegment(s); out.add(b.build()) }
        return out
    }

    private fun auth(cfg: SyncConfig): String {
        val raw = "${cfg.account}:${cfg.password}"
        return "Basic " + Base64.encodeToString(raw.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
    }

    // 确保父目录存在（坚果云对不存在目录的 PUT 会失败；MKCOL 已存在时返回 405，忽略）
    private suspend fun ensureParent(cfg: SyncConfig) = withContext(Dispatchers.IO) {
        for (u in parentUrls(cfg)) {
            try {
                val req = Request.Builder().url(u).header("Authorization", auth(cfg))
                    .method("MKCOL", null).build()
                client.newCall(req).execute().use { /* 405 已存在 / 201 已建，都忽略 */ }
            } catch (_: Exception) { }
        }
    }

    suspend fun pull(cfg: SyncConfig): String? = withContext(Dispatchers.IO) {
        val req = Request.Builder().url(fileUrl(cfg)).header("Authorization", auth(cfg)).build()
        client.newCall(req).execute().use { resp ->
            if (resp.code == 404) return@use null
            if (!resp.isSuccessful) throw friendly(resp.code)
            resp.body?.string()
        }
    }

    suspend fun push(cfg: SyncConfig, json: String) = withContext(Dispatchers.IO) {
        ensureParent(cfg)
        val body = json.toRequestBody("application/json".toMediaType())
        val req = Request.Builder().url(fileUrl(cfg)).header("Authorization", auth(cfg)).put(body).build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw friendly(resp.code)
        }
    }

    private fun friendly(code: Int): Exception = Exception(when (code) {
        401 -> "账号或应用密码错误（要用坚果云「应用密码」，不是登录密码）"
        403 -> "没有权限访问该路径，请检查账号"
        404 -> "同步文件不存在（首次同步会自动创建）"
        409 -> "目录创建冲突，请稍后重试"
        507 -> "坚果云空间不足"
        0 -> "网络不可用，请检查网络"
        else -> "坚果云错误（HTTP $code）"
    })
}
