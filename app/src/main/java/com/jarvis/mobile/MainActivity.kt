package com.jarvis.mobile

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private val Night = Color(0xFF080D1B)
private val Panel = Color(0xFF111A2D)
private val Cyan = Color(0xFF58E6F5)
private val White = Color(0xFFF4F7FF)
private val Muted = Color(0xFF93A2BC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 27)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 27)
        setContent { JarvisLocalApp() }
    }
}

private data class ChatLine(val text: String, val fromUser: Boolean)

@Composable
private fun JarvisLocalApp() {
    val context = LocalContext.current
    val downloader = remember { ResumableModelDownloader(context) }
    val engine = remember { LocalLlmEngine() }
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("jarvis-local", Context.MODE_PRIVATE) }
    var selectedTab by remember { mutableStateOf("چت") }
    var selectedId by remember { mutableStateOf(prefs.getString("selected_model", ModelCatalog.all[1].id) ?: ModelCatalog.all[1].id) }
    var loadedId by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var busyDownload by remember { mutableStateOf<String?>(null) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var downloadLabel by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var updateStatus by remember { mutableStateOf("در حال بررسی نسخه جدید…") }
    var draft by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(listOf<ChatLine>()) }
    val selectedModel = ModelCatalog.all.first { it.id == selectedId }
    val memoryGb = remember { runCatching {
        val info = ActivityManager.MemoryInfo()
        (context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(info)
        (info.totalMem / (1024.0 * 1024.0 * 1024.0)).toInt()
    }.getOrDefault(4) }

    DisposableEffect(Unit) { onDispose { engine.close() } }

    LaunchedEffect(Unit) {
        updateStatus = JarvisUpdater.checkAndPrepare(context)
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, background = Night, surface = Panel,
        onPrimary = Night, onBackground = White, onSurface = White
    )) {
        Column(Modifier.fillMaxSize().background(Night)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("JARVIS", color = White, fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                    Text("LOCAL AI • ON-DEVICE", color = Cyan, fontSize = 9.sp, letterSpacing = 2.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(if (loadedId != null) "● محلی فعال" else "○ آفلاین", color = if (loadedId != null) Cyan else Muted, fontSize = 11.sp)
                    TextButton(onClick = { scope.launch { updateStatus = "در حال بررسی…"; updateStatus = JarvisUpdater.checkAndPrepare(context) } }) { Text("بررسی به‌روزرسانی", color = Cyan, fontSize = 10.sp) }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("چت", "کنترل", "مدل‌ها").forEach { tab ->
                    FilterChip(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        label = { Text(tab) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Cyan, selectedLabelColor = Night)
                    )
                }
            }
            Text(updateStatus, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp))
            error?.let {
                Text(it, color = Color(0xFFFFB4AB), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp))
            }
            if (selectedTab == "مدل‌ها") {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("کتابخانه مدل‌های محلی", color = White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("فقط مدل انتخابی دانلود می‌شود؛ فایل مدل داخل APK نیست.", color = Muted, fontSize = 12.sp)
                        Text("RAM دستگاه: حدود $memoryGb GB", color = Cyan, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                    items(ModelCatalog.all) { model ->
                        val installed = downloader.isInstalled(model)
                        val isDownloading = busyDownload == model.id
                        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(20.dp)) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(model.name, color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    if (loadedId == model.id) Text("در حال اجرا", color = Cyan, fontSize = 10.sp)
                                    else if (selectedId == model.id) Text("انتخاب‌شده", color = Cyan, fontSize = 10.sp)
                                }
                                Text(model.tier, color = Cyan, fontSize = 11.sp)
                                Text(model.description, color = Muted, fontSize = 12.sp)
                                Text("حجم: ${model.sizeLabel}  •  RAM پیشنهادی: ${model.minRamGb} GB", color = Muted, fontSize = 11.sp)
                                Text(model.licenseNote, color = Muted, fontSize = 10.sp)
                                if (isDownloading) {
                                    LinearProgressIndicator(progress = { downloadProgress }, modifier = Modifier.fillMaxWidth(), color = Cyan)
                                    Text(downloadLabel, color = Muted, fontSize = 10.sp)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!installed) {
                                        Button(
                                            enabled = busyDownload == null,
                                            onClick = {
                                                error = null
                                                busyDownload = model.id
                                                downloadProgress = 0f
                                                scope.launch {
                                                    try {
                                                        downloader.download(model) { done, total ->
                                                            downloadProgress = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
                                                            downloadLabel = if (total > 0) "${formatBytes(done)} / ${formatBytes(total)}" else formatBytes(done)
                                                        }
                                                        downloadProgress = 1f
                                                    } catch (t: Throwable) {
                                                        error = t.message ?: "دانلود متوقف شد؛ فایل موقت برای ادامه حفظ شده است."
                                                    } finally {
                                                        busyDownload = null
                                                    }
                                                }
                                            }
                                        ) { Text(if (downloader.partialFile(model).exists()) "ادامه دانلود" else "دانلود مدل") }
                                    } else {
                                        OutlinedButton(onClick = {
                                            selectedId = model.id
                                            prefs.edit().putString("selected_model", model.id).apply()
                                            error = null
                                        }) { Text(if (selectedId == model.id) "انتخاب شده" else "انتخاب مدل") }
                                        Button(
                                            enabled = !loading,
                                            onClick = {
                                                loading = true
                                                error = null
                                                scope.launch {
                                                    try {
                                                        engine.load(downloader.modelFile(model))
                                                        loadedId = model.id
                                                        selectedId = model.id
                                                        prefs.edit().putString("selected_model", model.id).apply()
                                                        selectedTab = "چت"
                                                    } catch (t: Throwable) {
                                                        error = "بارگذاری مدل ناموفق بود: ${t.message}"
                                                    } finally { loading = false }
                                                }
                                            }
                                        ) { Text(if (loading && selectedId == model.id) "در حال بارگذاری…" else "اجرای مدل") }
                                    }
                                }
                                if (memoryGb < model.minRamGb) {
                                    Text("هشدار: RAM دستگاه از مقدار پیشنهادی کمتر است؛ احتمال کندی یا بسته‌شدن برنامه وجود دارد.", color = Color(0xFFFFC46B), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == "کنترل") {
                JarvisControlPanel(engine = engine, modelLoaded = loadedId != null)
            } else {
                Column(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Column(Modifier.padding(13.dp)) {
                            Text(if (loadedId != null) "مدل فعال: ${ModelCatalog.all.first { it.id == loadedId }.name}" else "مدل محلی بارگذاری نشده", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(if (loadedId != null) "پاسخ‌ها روی همین دستگاه تولید می‌شوند." else "از بخش «مدل‌ها» یک مدل را دانلود و اجرا کن.", color = Muted, fontSize = 11.sp)
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages) { line ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.fromUser) Arrangement.End else Arrangement.Start) {
                                Surface(color = if (line.fromUser) Color(0xFF16465A) else Panel, shape = RoundedCornerShape(16.dp)) {
                                    Text(line.text, color = White, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("پیامت را بنویس…", color = Muted) },
                            enabled = !loading && loadedId != null,
                            shape = RoundedCornerShape(18.dp),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                val prompt = draft.trim()
                                if (prompt.isNotEmpty() && loadedId != null) {
                                    draft = ""
                                    messages = messages + ChatLine(prompt, true) + ChatLine("", false)
                                    val answerIndex = messages.lastIndex
                                    scope.launch {
                                        try {
                                            engine.reply(prompt) { token ->
                                                val copy = messages.toMutableList()
                                                copy[answerIndex] = ChatLine(copy[answerIndex].text + token, false)
                                                messages = copy
                                            }
                                        } catch (t: Throwable) {
                                            val copy = messages.toMutableList()
                                            copy[answerIndex] = ChatLine("خطا در تولید پاسخ: ${t.message}", false)
                                            messages = copy
                                        }
                                    }
                                }
                            }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = White, unfocusedTextColor = White,
                                focusedBorderColor = Cyan, unfocusedBorderColor = Color(0xFF29415C),
                                cursorColor = Cyan
                            )
                        )
                        Button(
                            enabled = !loading && loadedId != null && draft.isNotBlank(),
                            onClick = {
                                val prompt = draft.trim()
                                if (prompt.isNotEmpty()) {
                                    draft = ""
                                    messages = messages + ChatLine(prompt, true) + ChatLine("", false)
                                    val answerIndex = messages.lastIndex
                                    scope.launch {
                                        try {
                                            engine.reply(prompt) { token ->
                                                val copy = messages.toMutableList()
                                                copy[answerIndex] = ChatLine(copy[answerIndex].text + token, false)
                                                messages = copy
                                            }
                                        } catch (t: Throwable) {
                                            val copy = messages.toMutableList()
                                            copy[answerIndex] = ChatLine("خطا در تولید پاسخ: ${t.message}", false)
                                            messages = copy
                                        }
                                    }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)
                        ) { Text("ارسال") }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}
