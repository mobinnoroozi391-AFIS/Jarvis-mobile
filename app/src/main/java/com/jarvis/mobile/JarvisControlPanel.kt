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
import kotlinx.coroutines.launch

@Composable
fun JarvisControlPanel(engine:LocalLlmEngine,modelLoaded:Boolean){
 val context=LocalContext.current;val scope= rememberCoroutineScope()
 var command by remember{mutableStateOf("")};var result by remember{mutableStateOf("مدل محلی را بارگذاری و دسترسی کنترل را فعال کن.")}
 var enabled by remember{mutableStateOf(JarvisAccessibilityService.isEnabled(context))};var busy by remember{mutableStateOf(false)};var screenSnapshot by remember{mutableStateOf("برای مشاهده ساختار صفحه، دکمه بررسی صفحه را بزن.")};var notificationSummary by remember{mutableStateOf(JarvisNotificationListener.latestSummary)}
 suspend fun process(input:String){
  if(!modelLoaded){result="ابتدا یک مدل محلی را از بخش مدل‌ها اجرا کن.";return}
  if(!JarvisAccessibilityService.isEnabled(context)){result="ابتدا دسترسی Accessibility را فعال کن.";return}
  busy=true;result="مدل محلی در حال تحلیل فرمان است…"
  try{
   val actions=LocalCommandPlanner(engine).plan(input)
   if(actions.isEmpty()) result="فرمان به اقدام پشتیبانی‌شده تبدیل نشد؛ واضح‌تر بگو."
   else {val svc=JarvisAccessibilityService.instance;if(svc==null)result="سرویس کنترل فعال نیست." else result=actions.mapIndexed{i,a->"${i+1}. "+svc.executeAction(a)}.joinToString("\n")}
  }catch(t:Throwable){result="خطای تحلیل: "+(t.message?:"نامشخص")}finally{busy=false}
 }
 val voice=rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()){r->
  val spoken=r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
  if(!spoken.isNullOrBlank()){command=spoken;scope.launch{process(spoken)}}
 }
 Column(Modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Text("عامل هوشمند کنترل گوشی",color=Color.White,fontSize=21.sp)
  Text(if(modelLoaded)"مغز محلی متصل است؛ فرمان روی دستگاه تحلیل می‌شود." else "برای فهم زبان طبیعی، ابتدا مدل محلی را اجرا کن.",color=Color(0xFF93A2BC),fontSize=12.sp)
  Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111A2D)),shape=RoundedCornerShape(16.dp)){
   Column(Modifier.fillMaxWidth().padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(if(enabled)"● دسترسی کنترل فعال است" else "○ دسترسی کنترل فعال نیست",color=if(enabled)Color(0xFF58E6F5)else Color(0xFFFFC46B))
    Button(onClick={context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))},modifier=Modifier.fillMaxWidth()){Text(if(enabled)"مدیریت دسترسی" else "فعال‌سازی دسترسی کنترل گوشی")}
    Text("در تنظیمات اندروید، JARVIS - کنترل گوشی را روشن کن.",color=Color(0xFF93A2BC),fontSize=11.sp)
    OutlinedButton(onClick={context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))},modifier=Modifier.fillMaxWidth()){Text("فعال‌سازی دسترسی اعلان‌ها")}
   }
  }
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   OutlinedButton(onClick={screenSnapshot=JarvisAccessibilityService.instance?.inspectActiveWindow() ?: "سرویس Accessibility فعال نیست."},modifier=Modifier.weight(1f)){Text("بررسی صفحه فعلی")}
   OutlinedButton(onClick={notificationSummary=JarvisNotificationListener.latestSummary},modifier=Modifier.weight(1f)){Text("خواندن اعلان‌ها")}
  }
  Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111A2D)),shape=RoundedCornerShape(14.dp)) {
   Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
    Text("ساختار رابط کاربری",color=Color(0xFF58E6F5),fontSize=12.sp)
    Text(screenSnapshot,color=Color.White,fontSize=10.sp)
   }
  }
  Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111A2D)),shape=RoundedCornerShape(14.dp)) {
   Column(Modifier.fillMaxWidth().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
    Text("اعلان‌های اخیر",color=Color(0xFF58E6F5),fontSize=12.sp)
    Text(notificationSummary,color=Color.White,fontSize=10.sp)
   }
  }
  OutlinedTextField(value=command,onValueChange={command=it},modifier=Modifier.fillMaxWidth(),label={Text("فرمان طبیعی فارسی")},placeholder={Text("مثلاً تلگرام را باز کن و در جستجو بنویس…")})
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
   Button(enabled=!busy,onClick={
    val i=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,"fa-IR");putExtra(RecognizerIntent.EXTRA_PROMPT,"فرمانت را بگو")}
    runCatching{voice.launch(i)}.onFailure{result="تشخیص گفتار در دسترس نیست."}
   },modifier=Modifier.weight(1f)){Text("🎙 فرمان صوتی")}
   Button(enabled=!busy&&command.isNotBlank(),onClick={scope.launch{process(command)}},modifier=Modifier.weight(1f)){Text(if(busy)"در حال اجرا…" else "تحلیل و اجرا")}
  }
  Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111A2D)),shape=RoundedCornerShape(14.dp)){Text(result,color=Color.White,modifier=Modifier.fillMaxWidth().padding(14.dp),fontSize=13.sp)}
  Text("پشتیبانی: ناوبری، لمس و نگه‌داشتن عناصر، نوشتن، اسکرول و سوایپ، برنامه‌ها، شماره‌گیر، پیش‌نویس پیامک، وب، زنگ و تایمر، تنظیمات وای‌فای و بلوتوث، دوربین، صدا و رسانه. ارسال پیام و کارهای حساس خودکار انجام نمی‌شوند.",color=Color(0xFF93A2BC),fontSize=11.sp)
 }
}
