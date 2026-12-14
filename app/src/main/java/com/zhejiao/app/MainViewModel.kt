package com.zhejiao.app

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zhejiao.app.data.AppDatabase
import com.zhejiao.app.data.Item
import com.zhejiao.app.data.ItemJson
import com.zhejiao.app.sync.SyncConfig
import com.zhejiao.app.sync.WebDavSync
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).itemDao()
    private val sync = WebDavSync()
    private val prefs = app.getSharedPreferences("zhejiao", 0)

    val items: StateFlow<List<Item>> = dao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // 启动时若已配置坚果云，静默拉取一次（合并其他设备的改动）
        viewModelScope.launch {
            kotlinx.coroutines.delay(1200)
            val cfg = loadConfig() ?: return@launch
            try {
                val remote = sync.pull(cfg) ?: return@launch
                val (remoteItems, remoteTs) = ItemJson.decode(remote)
                if (remoteTs > localTs() && remoteItems.isNotEmpty()) {
                    dao.clear(); dao.upsertAll(remoteItems)
                    prefs.edit().putLong("localTs", remoteTs).putLong("lastSync", System.currentTimeMillis()).apply()
                }
            } catch (_: Exception) { }
        }
    }

    fun addOrUpdate(item: Item) = viewModelScope.launch {
        dao.upsert(item); pushSilent()
    }

    fun delete(item: Item) = viewModelScope.launch {
        dao.delete(item); pushSilent()
    }

    fun importFrom(uri: Uri, onResult: (String) -> Unit) = viewModelScope.launch {
        try {
            val json = getApplication<Application>().contentResolver.openInputStream(uri)?.use { ins ->
                ins.readBytes().toString(Charsets.UTF_8)
            } ?: throw Exception("无法读取文件")
            val (remoteItems, _) = ItemJson.decode(json)
            if (remoteItems.isEmpty()) throw Exception("文件里没有有效记录")
            dao.clear(); dao.upsertAll(remoteItems)
            pushSilent()
            onResult("已导入 ${remoteItems.size} 条记录")
        } catch (e: Exception) {
            onResult(e.message ?: "导入失败")
        }
    }

    fun saveConfig(account: String, password: String, path: String) {
        prefs.edit().putString("account", account)
            .putString("password", password)
            .putString("path", path.ifBlank { "/折角/ledger.json" })
            .apply()
    }

    fun loadConfig(): SyncConfig? {
        val a = prefs.getString("account", null) ?: return null
        val p = prefs.getString("password", null) ?: return null
        val path = prefs.getString("path", "/折角/ledger.json") ?: "/折角/ledger.json"
        return SyncConfig(a, p, path)
    }

    fun clearConfig() { prefs.edit().remove("account").remove("password").remove("path").apply() }
    fun lastSync(): Long = prefs.getLong("lastSync", 0)
    private fun localTs(): Long = prefs.getLong("localTs", 0)

    private fun pushSilent() {
        val cfg = loadConfig() ?: return
        viewModelScope.launch {
            try {
                val all = dao.getAll()
                val ts = System.currentTimeMillis()
                sync.push(cfg, ItemJson.encode(all, ts))
                prefs.edit().putLong("localTs", ts).putLong("lastSync", ts).apply()
            } catch (_: Exception) { }
        }
    }

    fun syncNow(onResult: (String) -> Unit) = viewModelScope.launch {
        val cfg = loadConfig()
        if (cfg == null) { onResult("请先配置坚果云账号"); return@launch }
        try {
            val remote = sync.pull(cfg)
            val all = dao.getAll()
            if (remote != null) {
                val (remoteItems, remoteTs) = ItemJson.decode(remote)
                if (remoteTs > localTs() && remoteItems.isNotEmpty()) {
                    dao.clear(); dao.upsertAll(remoteItems)
                    prefs.edit().putLong("localTs", remoteTs).putLong("lastSync", System.currentTimeMillis()).apply()
                    onResult("已从坚果云取回 ${remoteItems.size} 条")
                    return@launch
                }
            }
            val ts = System.currentTimeMillis()
            sync.push(cfg, ItemJson.encode(all, ts))
            prefs.edit().putLong("localTs", ts).putLong("lastSync", ts).apply()
            onResult("已上传 ${all.size} 条到坚果云")
        } catch (e: Exception) {
            onResult(e.message ?: "同步失败")
        }
    }
}
