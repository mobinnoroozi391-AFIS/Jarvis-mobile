package com.jarvis.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF080D1B)
private val Panel = Color(0xFF111A2D)
private val PanelLight = Color(0xFF18243B)
private val Cyan = Color(0xFF58E6F5)
private val Blue = Color(0xFF668BFF)
private val Muted = Color(0xFF93A2BC)
private val White = Color(0xFFF4F7FF)
private val Green = Color(0xFF65E6B0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 13, 27)
        window.navigationBarColor = android.graphics.Color.rgb(8, 13, 27)
        setContent { JarvisApp() }
    }
}

private data class Feature(
    val symbol: String,
    val title: String,
    val subtitle: String,
    val status: String,
    val detail: String
)

private val features = listOf(
    Feature("◉", "هوش مصنوعی", "گفت‌وگوی هوشمند و چندمدلی", "در حال آماده‌سازی", "مرکز گفت‌وگوی JARVIS؛ اتصال مدل‌های محلی، مدیریت نشست‌ها، تاریخچه و انتخاب هوشمند مدل."),
    Feature("✦", "مدیریت مدل‌ها", "مدل‌های محلی و ابری", "غیرفعال", "مدیریت مدل‌ها، بررسی سازگاری سخت‌افزار، وضعیت دانلود، فضای موردنیاز و انتخاب موتور اجرا."),
    Feature("◌", "فرمان صوتی", "صحبت کن؛ JARVIS بشنود", "غیرفعال", "رابط صوتی فارسی و انگلیسی، تشخیص گفتار، پاسخ صوتی و حالت مکالمه پیوسته."),
    Feature("⌘", "کنترل دستگاه", "برنامه‌ها و تنظیمات", "غیرفعال", "مرکز فرمان دستگاه برای اجرای برنامه‌ها، کار با فایل‌ها و انجام عملیات مجاز اندروید."),
    Feature("▤", "حافظه هوشمند", "یادآوری و شناخت ترجیحات", "غیرفعال", "حافظه کوتاه‌مدت و بلندمدت، جست‌وجوی خاطرات، کنترل حریم خصوصی و همگام‌سازی رمزنگاری‌شده."),
    Feature("⇄", "اتصال دستگاه‌ها", "موبایل، تبلت و رایانه", "غیرفعال", "اتصال امن دستگاه‌ها، انتقال وظایف و همگام‌سازی وضعیت و حافظه بین دستگاه‌ها."),
    Feature("⚡", "مرکز وظایف", "عامل‌های هوشمند و اتوماسیون", "غیرفعال", "ساخت گردش‌کار، اجرای چندمرحله‌ای وظایف، مشاهده پیشرفت و تأیید عملیات حساس."),
    Feature("▧", "فایل‌ها و پروژه‌ها", "ساخت، تحلیل و سازمان‌دهی", "غیرفعال", "دسترسی کنترل‌شده به فایل‌ها، خلاصه‌سازی، تولید پروژه و مدیریت خروجی‌ها."),
    Feature("◈", "اتصال API", "ارائه‌دهندگان هوش مصنوعی", "خاموش", "ثبت چند ارائه‌دهنده، اولویت‌بندی، تست اتصال و پشتیبانی از جایگزینی خودکار؛ فعلاً هیچ درخواست ابری ارسال نمی‌شود."),
    Feature("⚙", "تنظیمات", "شخصی‌سازی JARVIS", "آماده طراحی", "زبان، ظاهر، مجوزها، حریم خصوصی، اعلان‌ها، پشتیبان‌گیری و تنظیمات پیشرفته.")
)

@Composable
private fun JarvisApp() {
    var selectedTab by remember { mutableStateOf("خانه") }
    var selectedFeature by remember { mutableStateOf<Feature?>(null) }
    var query by remember { mutableStateOf("") }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = Night) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF101D38), Night, Color(0xFF080D1B))))
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    if (selectedFeature != null) {
                        FeatureDetail(selectedFeature!!, onBack = { selectedFeature = null })
                    } else {
                        when (selectedTab) {
                            "خانه" -> HomeScreen(onFeature = { selectedFeature = it }, onChat = { selectedTab = "گفت‌وگو" })
                            "گفت‌وگو" -> ChatScreen(query = query, onQuery = { query = it })
                            "قابلیت‌ها" -> FeaturesScreen(onFeature = { selectedFeature = it })
                            "پروفایل" -> ProfileScreen(onFeature = { selectedFeature = it })
                        }
                        BottomBar(selected = selectedTab, onSelect = { selectedTab = it })
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(onFeature: (Feature) -> Unit, onChat: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("JARVIS", color = White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                    Text("PERSONAL AI SYSTEM", color = Muted, fontSize = 9.sp, letterSpacing = 2.2.sp)
                }
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Cyan.copy(alpha = .25f), Blue.copy(alpha = .25f)))),
                    contentAlignment = Alignment.Center
                ) { Text("J", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Bold) }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.background(Brush.linearGradient(listOf(Color(0xFF173C61), Color(0xFF242454), Color(0xFF142039))))
                        .padding(22.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(CircleShape).background(Green))
                            Spacer(Modifier.width(8.dp))
                            Text("سیستم آماده‌ی توسعه است", color = Green, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text("سلام، من جارویس هستم.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        Text("دستیار شخصی تو؛ از یک گفت‌وگوی هوشمند تا مدیریت دنیای دیجیتال.", color = Color(0xFFCBD7EC), fontSize = 13.sp, lineHeight = 21.sp)
                        Button(onClick = onChat, colors = ButtonDefaults.buttonColors(containerColor = Cyan), shape = RoundedCornerShape(14.dp)) {
                            Text("ورود به مرکز گفت‌وگو  ←", color = Night, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("۰", "مدل فعال", "محلی", Modifier.weight(1f))
                MetricCard("۱۰", "بخش اصلی", "قابل توسعه", Modifier.weight(1f))
                MetricCard("۲", "زبان", "FA / EN", Modifier.weight(1f))
            }
        }
        item {
            SectionHeader("مرکز فرمان", "قابلیت‌های اصلی")
        }
        items(features.take(6)) { feature ->
            FeatureRow(feature = feature, onClick = { onFeature(feature) })
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("حریم خصوصی در اولویت است", color = White, fontWeight = FontWeight.Bold)
                    Text("در این نسخه، اتصال ابری و ارسال درخواست به API خاموش است. وضعیت هر قابلیت شفاف نمایش داده می‌شود.", color = Muted, fontSize = 12.sp, lineHeight = 19.sp)
                }
            }
        }
    }
}

@Composable
private fun MetricCard(value: String, label: String, hint: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = Cyan, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(hint, color = Muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun FeatureRow(feature: Feature, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(15.dp)).background(PanelLight), contentAlignment = Alignment.Center) {
                Text(feature.symbol, color = Cyan, fontSize = 23.sp)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(feature.title, color = White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(feature.subtitle, color = Muted, fontSize = 11.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(feature.status, color = if (feature.status == "خاموش" || feature.status == "غیرفعال") Muted else Cyan, fontSize = 9.sp)
                Text("‹", color = Muted, fontSize = 23.sp)
            }
        }
    }
}

@Composable
private fun FeaturesScreen(onFeature: (Feature) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("قابلیت‌های JARVIS", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("همه ابزارهایی که قرار است به دستیار شخصی‌ات اضافه شوند.", color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
        }
        items(features) { FeatureRow(it) { onFeature(it) } }
    }
}

@Composable
private fun FeatureDetail(feature: Feature, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text("← بازگشت", color = Cyan, modifier = Modifier.clickable { onBack() }.padding(vertical = 8.dp))
        Box(Modifier.size(72.dp).clip(RoundedCornerShape(22.dp)).background(PanelLight), contentAlignment = Alignment.Center) {
            Text(feature.symbol, color = Cyan, fontSize = 34.sp)
        }
        Text(feature.title, color = White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text(feature.subtitle, color = Muted, fontSize = 14.sp)
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("درباره این بخش", color = Cyan, fontWeight = FontWeight.Bold)
                Text(feature.detail, color = White, fontSize = 14.sp, lineHeight = 23.sp)
            }
        }
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("وضعیت قابلیت", color = Muted, modifier = Modifier.weight(1f))
                Text(feature.status, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        Text("این بخش در نقشه راه محصول قرار دارد؛ تا زمان پیاده‌سازی، عملکرد آن فعال نیست.", color = Muted, fontSize = 12.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun ChatScreen(query: String, onQuery: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("مرکز گفت‌وگو", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("رابط گفت‌وگوی JARVIS", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(100.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF174B67), Color(0xFF29285A)))), contentAlignment = Alignment.Center) {
                    Text("J", color = Cyan, fontSize = 54.sp, fontWeight = FontWeight.Light)
                }
                Text("آماده‌ام برای شروع", color = White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("موتور گفت‌وگو هنوز متصل نشده است.", color = Muted, fontSize = 12.sp)
                Text("پس از راه‌اندازی مدل، پیام‌ها از همین بخش ارسال می‌شوند.", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }
        TextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("پیامت را بنویس…", color = Muted) },
            enabled = false,
            shape = RoundedCornerShape(18.dp),
            colors = TextFieldDefaults.colors(
                disabledContainerColor = Panel,
                disabledTextColor = White,
                disabledIndicatorColor = Color.Transparent,
                disabledPlaceholderColor = Muted
            )
        )
        Text("ارسال پیام پس از اتصال موتور هوش مصنوعی فعال می‌شود.", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun ProfileScreen(onFeature: (Feature) -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("فضای شخصی", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Panel), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(58.dp).clip(CircleShape).background(PanelLight), contentAlignment = Alignment.Center) {
                    Text("M", color = Cyan, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("کاربر JARVIS", color = White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("پروفایل محلی دستگاه", color = Muted, fontSize = 11.sp)
                }
            }
        }
        FeatureRow(features.last()) { onFeature(features.last()) }
        FeatureRow(features[4]) { onFeature(features[4]) }
        FeatureRow(features[8]) { onFeature(features[8]) }
        Text("نسخه ۰.۱.۰ • پیش‌نمایش رابط کاربری", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun BottomBar(selected: String, onSelect: (String) -> Unit) {
    val tabs = listOf("خانه" to "⌂", "گفت‌وگو" to "◉", "قابلیت‌ها" to "✦", "پروفایل" to "◌")
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF0C1425))
            .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding().coerceAtLeast(4.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (name, icon) ->
            val active = selected == name
            Column(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(name) }.padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(icon, color = if (active) Cyan else Muted, fontSize = 19.sp)
                Text(name, color = if (active) Cyan else Muted, fontSize = 10.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}
