package com.jarvis.mobile

import android.content.Intent
import android.provider.Settings
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
fun JarvisControlPanel() {
    val context = LocalContext.current
    var command by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("برای شروع، دسترسی کنترل گوشی را فعال کن.") }
    var enabled by remember { mutableStateOf(JarvisAccessibilityService.isEnabled(context)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { response ->
        val spoken = response.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            command = spoken
            result = JarvisAccessibilityService.execute(spoken) ?: "سرویس فعال نیست؛ ابتدا دسترسی کنترل گوشی را فعال کن."
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("کنترل هوشمند گوشی", color = Color.White, fontSize = 21.sp)
        Text("فرمان را فارسی بگو یا بنویس. برای تعامل با برنامه‌های دیگر، سرویس دسترس‌پذیری باید توسط خودت فعال شود.", color = Color(0xFF93A2BC), fontSize = 12.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111A2D)), shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (enabled) "● دسترسی کنترل فعال است" else "○ دسترسی کنترل فعال نیست", color = if (enabled) Color(0xFF58E6F5) else Color(0xFFFFC46B))
                Button(onClick = {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }, modifier = Modifier.fillMaxWidth()) { Text(if (enabled) "مدیریت دسترسی" else "فعال‌سازی دسترسی کنترل گوشی") }
                Text("در صفحه تنظیمات، JARVIS - کنترل گوشی را پیدا کن و روشنش کن.", color = Color(0xFF93A2BC), fontSize = 11.sp)
            }
        }
        OutlinedTextField(
            value = command, onValueChange = { command = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("فرمان فارسی") },
            placeholder = { Text("مثلاً: تلگرام را باز کن") },
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "فرمانت را بگو")
                }
                runCatching { launcher.launch(intent) }.onFailure { result = "تشخیص گفتار روی این دستگاه در دسترس نیست." }
            }, modifier = Modifier.weight(1f)) { Text("🎙 فرمان صوتی") }
            Button(onClick = {
                enabled = JarvisAccessibilityService.isEnabled(context)
                result = if (!enabled) "ابتدا دسترسی کنترل گوشی را فعال کن."
                    else JarvisAccessibilityService.execute(command) ?: "سرویس هنوز آماده نیست؛ چند لحظه صبر کن."
            }, modifier = Modifier.weight(1f), enabled = command.isNotBlank()) { Text("اجرا") }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111A2D)), shape = RoundedCornerShape(14.dp)) {
            Text(result, color = Color.White, modifier = Modifier.fillMaxWidth().padding(14.dp), fontSize = 13.sp)
        }
        Text("فرمان‌های فعلی: «باز کن کروم»، «برو خانه»، «برگرد عقب»، «اعلان‌ها را باز کن»، «تنظیمات سریع»، «روی جستجو بزن»، «بنویس سلام»، «برو پایین».", color = Color(0xFF93A2BC), fontSize = 11.sp)
    }
}
