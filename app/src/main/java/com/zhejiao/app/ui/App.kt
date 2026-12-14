package com.zhejiao.app.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zhejiao.app.MainViewModel
import com.zhejiao.app.data.Item
import com.zhejiao.app.data.ItemJson
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.util.Date
import java.util.Locale

private val TYPES = listOf(
    "book" to "书", "movie" to "影", "music" to "音",
    "tv" to "剧", "anime" to "漫", "doc" to "纪实", "column" to "专栏"
)
private val STATUS = listOf("想要", "进行中", "已完成", "搁置", "弃坑")

fun typeColor(type: String): Color = when (type) {
    "book" -> C1
    "movie" -> C2
    "music" -> C4
    "tv" -> C5
    "anime" -> C3
    "doc" -> C6
    "column" -> C0
    else -> C0
}

private sealed class Screen {
    object Home : Screen()
    object Calendar : Screen()
    object Stats : Screen()
    object Settings : Screen()
    data class Edit(val item: Item?) : Screen()
    data class Detail(val item: Item) : Screen()
}

@Composable
fun App(vm: MainViewModel) {
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    when (val s = screen) {
        is Screen.Home -> HomeScreen(
            vm = vm,
            onAdd = { screen = Screen.Edit(null) },
            onOpen = { screen = Screen.Detail(it) },
            onCalendar = { screen = Screen.Calendar },
            onStats = { screen = Screen.Stats },
            onSettings = { screen = Screen.Settings }
        )
        is Screen.Calendar -> CalendarScreen(
            vm = vm,
            onBack = { screen = Screen.Home },
            onOpen = { screen = Screen.Detail(it) }
        )
        is Screen.Stats -> StatsScreen(
            vm = vm,
            onBack = { screen = Screen.Home }
        )
        is Screen.Settings -> SettingsScreen(
            vm = vm,
            onBack = { screen = Screen.Home }
        )
        is Screen.Edit -> EditScreen(
            vm = vm,
            item = s.item,
            onDone = { screen = Screen.Home },
            onBack = { screen = Screen.Home }
        )
        is Screen.Detail -> DetailScreen(
            vm = vm,
            item = s.item,
            onBack = { screen = Screen.Home },
            onEdit = { screen = Screen.Edit(s.item) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(vm: MainViewModel, onAdd: () -> Unit, onOpen: (Item) -> Unit, onCalendar: () -> Unit, onStats: () -> Unit, onSettings: () -> Unit) {
    val items by vm.items.collectAsState()
    var filter by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }

    val filtered = if (filter == "all") items else items.filter { it.type == filter }
    val searched = if (query.isBlank()) filtered else filtered.filter {
        it.title.contains(query, true) || it.creator.contains(query, true) || it.note.contains(query, true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("折角", fontWeight = FontWeight.Bold) },
                actions = {
                    TextButton(onClick = onCalendar) { Text("月历", fontWeight = FontWeight.Medium) }
                    TextButton(onClick = onStats) { Text("统计", fontWeight = FontWeight.Medium) }
                    TextButton(onClick = onSettings) { Text("设置", fontWeight = FontWeight.Medium) }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = C0, contentColor = Color.White) {
                Icon(Icons.Filled.Add, contentDescription = "添加")
            }
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("搜索标题、作者、短评…", fontSize = 14.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(top = 4.dp)
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp).padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = filter == "all", onClick = { filter = "all" }, label = { Text("全部") })
                TYPES.forEach { (k, label) ->
                    FilterChip(selected = filter == k, onClick = { filter = k }, label = { Text(label) })
                }
            }
            if (searched.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(if (query.isNotBlank()) "没有匹配的记录" else "还没有记录，点右下角 + 添加", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(searched, key = { it.id }) { it ->
                        ItemCard(it, onClick = { onOpen(it) })
                    }
                }
            }
        }
    }

}

@Composable
private fun ItemCard(item: Item, onClick: () -> Unit) {
    val accent = typeColor(item.type)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(Modifier.padding(14.dp)) {
            Box(
                Modifier.width(4.dp).height(52.dp).background(accent, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.title.ifBlank { "（未命名）" },
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(item.status)
                }
                if (item.creator.isNotBlank()) {
                    Text(item.creator, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Stars(item.rating)
                    Spacer(Modifier.width(8.dp))
                    Text(typeLabel(item.type), fontSize = 12.sp, color = accent)
                    if (item.date.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(item.date, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
                if (item.note.isNotBlank()) {
                    Text(item.note, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: Int) {
    val (text, color) = when (status) {
        1 -> "进行中" to C0
        2 -> "已完成" to C1
        3 -> "搁置" to C2
        4 -> "弃坑" to Color(0xFF9AA0A6)
        else -> "想要" to Color(0xFF9AA0A6)
    }
    Text(
        text, fontSize = 11.sp, color = color,
        modifier = Modifier.background(color.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
private fun Stars(rating: Float) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        for (i in 1..5) {
            val on = rating >= i
            val half = !on && rating >= i - 0.5f
            Text(
                if (on || half) "★" else "☆",
                fontSize = 14.sp,
                color = if (on || half) Color(0xFFFF9500) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

private fun typeLabel(t: String) = TYPES.firstOrNull { it.first == t }?.second ?: t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditScreen(vm: MainViewModel, item: Item?, onDone: () -> Unit, onBack: () -> Unit) {
    var title by remember { mutableStateOf(item?.title ?: "") }
    var creator by remember { mutableStateOf(item?.creator ?: "") }
    var type by remember { mutableStateOf(item?.type ?: "book") }
    var status by remember { mutableStateOf(item?.status ?: 0) }
    var rating by remember { mutableStateOf(item?.rating ?: 0f) }
    var date by remember { mutableStateOf(item?.date ?: "") }
    var note by remember { mutableStateOf(item?.note ?: "") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (item == null) "添加记录" else "编辑记录") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "返回") }
                },
                actions = {
                    TextButton(onClick = {
                        if (title.isNotBlank()) {
                            vm.addOrUpdate(
                                Item(
                                    id = item?.id ?: java.util.UUID.randomUUID().toString(),
                                    type = type, title = title.trim(), creator = creator.trim(),
                                    status = status, rating = rating, date = date.trim(), note = note.trim()
                                )
                            )
                            onDone()
                        }
                    }) { Text("保存", fontWeight = FontWeight.Bold) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("标题 *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(creator, { creator = it }, label = { Text("作者 / 主创") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TYPES.forEach { (k, label) ->
                    FilterChip(selected = type == k, onClick = { type = k }, label = { Text(label) })
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                STATUS.forEachIndexed { i, label ->
                    FilterChip(selected = status == i, onClick = { status = i }, label = { Text(label) })
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("评分：", fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (i in 1..5) {
                        Text(
                            if (rating >= i) "★" else "☆",
                            fontSize = 28.sp,
                            color = if (rating >= i) Color(0xFFFF9500) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            modifier = Modifier.clickable { rating = if (rating == i.toFloat()) i - 0.5f else i.toFloat() }
                        )
                    }
                }
                Text(if (rating > 0) "$rating 分" else "未评分", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }

            OutlinedTextField(date, { date = it }, label = { Text("日期（如 2026-12-14）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(note, { note = it }, label = { Text("短评 / 备注") }, minLines = 3, modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailScreen(vm: MainViewModel, item: Item, onBack: () -> Unit, onEdit: () -> Unit) {
    val accent = typeColor(item.type)
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("详情") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "返回") } },
                actions = {
                    IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = "编辑") }
                    IconButton(onClick = { vm.delete(item); onBack() }) { Icon(Icons.Filled.Delete, contentDescription = "删除") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(item.title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            if (item.creator.isNotBlank()) Text(item.creator, fontSize = 15.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(typeLabel(item.type), fontSize = 13.sp, color = accent, modifier = Modifier.background(accent.copy(alpha = 0.14f), RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp))
                Spacer(Modifier.width(10.dp))
                StatusBadge(item.status)
            }
            Stars(item.rating)
            if (item.date.isNotBlank()) Text("日期：${item.date}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            if (item.note.isNotBlank()) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(12.dp)) {
                    Text(item.note, fontSize = 15.sp, modifier = Modifier.padding(14.dp))
                }
            }
        }
    }
}

@Composable
private fun SyncDialog(vm: MainViewModel, onDismiss: () -> Unit) {
    val cfg = remember { vm.loadConfig() }
    var account by remember { mutableStateOf(cfg?.account ?: "") }
    var password by remember { mutableStateOf(cfg?.password ?: "") }
    var path by remember { mutableStateOf(cfg?.path ?: "/折角/ledger.json") }
    var msg by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("坚果云同步") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("每人填自己的坚果云账号，数据各存各的。应用密码在坚果云「账户信息→安全选项→第三方应用管理」生成。", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                OutlinedTextField(account, { account = it }, label = { Text("坚果云账号（邮箱）") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(password, { password = it }, label = { Text("应用密码") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(path, { path = it }, label = { Text("同步文件路径") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (msg.isNotBlank()) Text(msg, fontSize = 13.sp, color = C0)
            }
        },
        confirmButton = {
            Button(
                enabled = !busy,
                onClick = {
                    if (account.isBlank() || password.isBlank()) { msg = "请填写账号和应用密码"; return@Button }
                    busy = true
                    vm.saveConfig(account.trim(), password.trim(), path.trim())
                    vm.syncNow { r -> msg = r; busy = false }
                }
            ) { Text(if (busy) "同步中…" else "保存并同步") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { vm.clearConfig(); onDismiss() }) { Text("清除") }
                TextButton(onClick = onDismiss) { Text("关闭") }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val items by vm.items.collectAsState()
    val total = items.size

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("统计") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) {
                Text("还没有数据", color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(pad).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard("总记录", "$total", Modifier.weight(1f))
                        StatCard("平均评分", avgRating(items), Modifier.weight(1f))
                        StatCard("已完成", "${items.count { it.status == 2 }}", Modifier.weight(1f))
                    }
                }
                item { Text("类型分布", fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                TYPES.forEach { (k, label) ->
                    val n = items.count { it.type == k }
                    if (n > 0) item { StatBar(label, typeColor(k), n, total) }
                }
                item { Text("状态分布", fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
                STATUS.forEachIndexed { i, label ->
                    val n = items.count { it.status == i }
                    if (n > 0) item { StatBar(label, statusColor(i), n, total) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val themeMode by vm.themeMode.collectAsState()
    val skin by vm.skin.collectAsState()
    var showSync by remember { mutableStateOf(false) }
    var account by remember { mutableStateOf(vm.loadConfig()?.account ?: "") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "返回") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("外观", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("auto" to "自动", "light" to "浅色", "dark" to "深色").forEach { (m, label) ->
                            FilterChip(selected = themeMode == m, onClick = { vm.setThemeMode(m) }, label = { Text(label) })
                        }
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("皮肤配色", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        SKINS.forEach { s ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(32.dp)
                                        .background(s.color, CircleShape)
                                        .border(
                                            width = if (skin == s.id) 3.dp else 0.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = CircleShape
                                        )
                                        .clickable { vm.setSkin(s.id) }
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(s.name, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("坚果云同步", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text(
                        if (account.isBlank()) "未配置" else "已配置：$account",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Button(onClick = { showSync = true }) { Text("同步设置") }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text("关于", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    Text("折角 · 原生版 v0.0.3", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }
    }

    if (showSync) {
        SyncDialog(vm, onDismiss = {
            showSync = false
            account = vm.loadConfig()?.account ?: ""
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CalendarScreen(vm: MainViewModel, onBack: () -> Unit, onOpen: (Item) -> Unit) {
    val items by vm.items.collectAsState()
    var yearMonth by remember { mutableStateOf(YearMonth.now()) }
    var selected by remember { mutableStateOf<LocalDate?>(null) }

    val dayItems = remember(items) {
        val map = HashMap<LocalDate, MutableList<Item>>()
        items.forEach { it -> map.getOrPut(it.localDate()) { mutableListOf() }.add(it) }
        map
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("月历") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "返回") } },
                actions = {
                    TextButton(onClick = { yearMonth = yearMonth.minusMonths(1) }) { Text("‹ 上月", fontWeight = FontWeight.Medium) }
                    TextButton(onClick = { yearMonth = yearMonth.plusMonths(1) }) { Text("下月 ›", fontWeight = FontWeight.Medium) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(12.dp)) {
            Text("${yearMonth.year} 年 ${yearMonth.monthValue} 月", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(bottom = 8.dp))
            Row(Modifier.fillMaxWidth()) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach {
                    Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                }
            }
            Spacer(Modifier.height(4.dp))
            val first = yearMonth.atDay(1)
            val offset = first.dayOfWeek.value - 1
            val daysInMonth = yearMonth.lengthOfMonth()
            var day = 1
            var row = 0
            while (day <= daysInMonth) {
                Row(Modifier.fillMaxWidth()) {
                    for (col in 0 until 7) {
                        val idx = row * 7 + col
                        if (idx < offset || day > daysInMonth) {
                            Box(Modifier.weight(1f).height(52.dp))
                        } else {
                            val d = yearMonth.atDay(day)
                            DayCell(d, dayItems[d]?.size ?: 0, selected == d, Modifier.weight(1f)) { selected = d }
                            day++
                        }
                    }
                }
                row++
            }
            Spacer(Modifier.height(12.dp))
            val sel = selected
            if (sel != null) {
                Text("${sel.monthValue} 月 ${sel.dayOfMonth} 日", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                val list = dayItems[sel]
                if (list.isNullOrEmpty()) {
                    Text("当天没有记录", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(list, key = { it.id }) { it -> ItemCard(it, onClick = { onOpen(it) }) }
                    }
                }
            } else {
                Text("点某一天查看当天记录", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun DayCell(day: LocalDate, count: Int, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val today = LocalDate.now()
    Column(
        modifier = modifier
            .height(52.dp)
            .clickable(onClick = onClick)
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent,
                RoundedCornerShape(8.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "${day.dayOfMonth}",
            fontSize = 13.sp,
            fontWeight = if (selected || day == today) FontWeight.Bold else FontWeight.Normal,
            color = if (day == today) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
        )
        if (count > 0) {
            Box(Modifier.size(6.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
        } else {
            Spacer(Modifier.height(6.dp))
        }
    }
}

private fun Item.localDate(): LocalDate {
    return try {
        LocalDate.parse(date.trim())
    } catch (_: Exception) {
        Instant.ofEpochMilli(updatedAt).atZone(ZoneId.systemDefault()).toLocalDate()
    }
}

private fun statusColor(status: Int): Color = when (status) {
    1 -> C0
    2 -> C1
    3 -> C2
    4 -> Color(0xFF9AA0A6)
    else -> Color(0xFF9AA0A6)
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun StatBar(label: String, color: Color, count: Int, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, fontSize = 13.sp, modifier = Modifier.width(48.dp))
        Box(
            Modifier.weight(1f).height(14.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(7.dp))
        ) {
            Box(
                Modifier.fillMaxWidth((count.toFloat() / total).coerceIn(0f, 1f)).height(14.dp).background(color, RoundedCornerShape(7.dp))
            )
        }
        Text("$count", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), modifier = Modifier.width(32.dp))
    }
}

private fun avgRating(items: List<Item>): String {
    val rated = items.filter { it.rating > 0 }
    return if (rated.isEmpty()) "—" else String.format(Locale.US, "%.1f", rated.map { it.rating }.average())
}
