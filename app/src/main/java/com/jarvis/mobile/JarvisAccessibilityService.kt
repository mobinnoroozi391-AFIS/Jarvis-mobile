package com.jarvis.mobile
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService:AccessibilityService() {
 override fun onServiceConnected(){ instance=this }
 override fun onAccessibilityEvent(event:AccessibilityEvent?) {
  if(event == null) return
  lastEvent = "${event.eventType}: ${event.packageName ?: "unknown"}"
  if(event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
     event.eventType == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED) {
   lastSnapshot = inspectActiveWindow()
  }
 }
 override fun onInterrupt()=Unit
 override fun onDestroy(){ if(instance===this) instance=null; super.onDestroy() }

 fun inspectActiveWindow():String {
  val root = rootInActiveWindow ?: return "پنجره فعالی برای بررسی در دسترس نیست."
  val lines = ArrayList<String>()
  fun walk(node:AccessibilityNodeInfo, depth:Int) {
   if(lines.size >= 160 || depth > 18) return
   val text = node.text?.toString()?.trim().orEmpty()
   val desc = node.contentDescription?.toString()?.trim().orEmpty()
   val id = node.viewIdResourceName?.substringAfterLast('/') ?: ""
   val label = listOf(text, desc, id).filter { it.isNotBlank() }.distinct().joinToString(" | ")
   if(label.isNotBlank() || node.isClickable || node.isEditable || node.isScrollable) {
    lines.add("${"  ".repeat(depth)}${node.className?.toString()?.substringAfterLast('.') ?: "View"}: ${label.ifBlank { "(بدون متن)" }}${if(node.isClickable) " [قابل‌کلیک]" else ""}${if(node.isEditable) " [ورودی]" else ""}${if(node.isScrollable) " [قابل‌اسکرول]" else ""}")
   }
   for(i in 0 until node.childCount) {
    val child = node.getChild(i) ?: continue
    walk(child, depth + 1)
    child.recycle()
    if(lines.size >= 160) break
   }
  }
  walk(root,0)
  root.recycle()
  return if(lines.isEmpty()) "ساختار قابل‌خواندنی در پنجره فعلی پیدا نشد." else lines.joinToString("\n")
 }

 fun executeAction(a:JarvisAction):String=try {
  when(a.name){
   "home"->global(GLOBAL_ACTION_HOME,"صفحه اصلی باز شد.")
   "back"->global(GLOBAL_ACTION_BACK,"بازگشت انجام شد.")
   "recents"->global(GLOBAL_ACTION_RECENTS,"برنامه‌های اخیر باز شدند.")
   "notifications"->global(GLOBAL_ACTION_NOTIFICATIONS,"اعلان‌ها باز شدند.")
   "quick_settings"->global(GLOBAL_ACTION_QUICK_SETTINGS,"تنظیمات سریع باز شد.")
   "lock"->if(Build.VERSION.SDK_INT>=28) global(GLOBAL_ACTION_LOCK_SCREEN,"درخواست قفل انجام شد.") else "قفل در این نسخه پشتیبانی نمی‌شود."
   "launch_app"->openApp(a.target)
   "click_text"->if(textAction(a.target,false)) "روی عنصر زدم." else "عنصر پیدا نشد."
   "long_click_text"->if(textAction(a.target,true)) "روی عنصر نگه داشتم." else "عنصر پیدا نشد."
   "type_text"->if(typeText(a.text)) "متن وارد شد." else "فیلد متنی فعالی پیدا نشد."
   "scroll"->if(scroll(if(a.value<0) AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD else AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)) "پیمایش انجام شد." else "ناحیه قابل پیمایش پیدا نشد."
   "swipe"->swipe(a.target)
   "dial"->launch(Intent(Intent.ACTION_DIAL,Uri.parse("tel:"+Uri.encode(a.target))),"شماره‌گیر باز شد.")
   "sms_compose"->launch(Intent(Intent.ACTION_SENDTO,Uri.parse("smsto:"+Uri.encode(a.target))).putExtra("sms_body",a.text),"پیش‌نویس پیامک باز شد؛ ارسال با خودت است.")
   "open_url"->{ val u=if(a.target.startsWith("http://")||a.target.startsWith("https://")) a.target else "https://"+a.target; launch(Intent(Intent.ACTION_VIEW,Uri.parse(u)),"سایت باز شد.") }
   "set_alarm"->launch(Intent(AlarmClock.ACTION_SET_ALARM).putExtra(AlarmClock.EXTRA_HOUR,a.value.coerceIn(0,23)).putExtra(AlarmClock.EXTRA_MINUTES,a.text.toIntOrNull()?.coerceIn(0,59)?:0),"صفحه تنظیم زنگ باز شد.")
   "set_timer"->launch(Intent(AlarmClock.ACTION_SET_TIMER).putExtra(AlarmClock.EXTRA_LENGTH,a.value.coerceIn(1,86400)),"صفحه تایمر باز شد.")
   "open_settings"->launch(Intent(Settings.ACTION_SETTINGS),"تنظیمات باز شد.")
   "wifi_settings"->launch(Intent(Settings.ACTION_WIFI_SETTINGS),"تنظیمات وای‌فای باز شد.")
   "bluetooth_settings"->launch(Intent(Settings.ACTION_BLUETOOTH_SETTINGS),"تنظیمات بلوتوث باز شد.")
   "camera"->launch(Intent("android.media.action.IMAGE_CAPTURE"),"دوربین باز شد.")
   "volume_up"->volume(AudioManager.ADJUST_RAISE,"صدا زیاد شد.")
   "volume_down"->volume(AudioManager.ADJUST_LOWER,"صدا کم شد.")
   "mute"->volume(AudioManager.ADJUST_MUTE,"صدای رسانه قطع شد.")
   "media_play_pause"->{ val m=getSystemService(Context.AUDIO_SERVICE) as AudioManager; m.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)); m.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP,KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)); "فرمان پخش/توقف ارسال شد." }
   else->"اقدام پشتیبانی نمی‌شود."
  }
 }catch(t:Throwable){"خطای اجرا: "+(t.message?: "نامشخص")}

 private fun global(id:Int,msg:String)=if(performGlobalAction(id)) msg else "اندروید اقدام را نپذیرفت."
 private fun launch(i:Intent,msg:String):String{i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(i);return msg}
 private fun volume(d:Int,msg:String):String{(getSystemService(Context.AUDIO_SERVICE) as AudioManager).adjustStreamVolume(AudioManager.STREAM_MUSIC,d,0);return msg}
 private fun openApp(name:String):String{
  val k=name.trim().lowercase(); val pm=packageManager
  val app=pm.getInstalledApplications(0).firstOrNull{pm.getApplicationLabel(it).toString().lowercase().contains(k)||it.packageName.lowercase().contains(k)}?:return "برنامه پیدا نشد."
  val i=pm.getLaunchIntentForPackage(app.packageName)?:return "امکان اجرای برنامه نیست."
  return launch(i,"برنامه "+pm.getApplicationLabel(app)+" باز شد.")
 }
 private fun textAction(target:String,long:Boolean):Boolean{
  val root=rootInActiveWindow?:return false; val nodes=root.findAccessibilityNodeInfosByText(target)
  val node=nodes.firstOrNull{it.isClickable||it.isLongClickable}?:nodes.firstOrNull()
  val ok=node?.performAction(if(long) AccessibilityNodeInfo.ACTION_LONG_CLICK else AccessibilityNodeInfo.ACTION_CLICK)==true
  nodes.forEach{it.recycle()};root.recycle();return ok
 }
 private fun typeText(value:String):Boolean{
  val root=rootInActiveWindow?:return false;val node=root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
  val args=Bundle().apply{putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value)}
  val ok=node?.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args)==true;node?.recycle();root.recycle();return ok
 }
 private fun scroll(id:Int):Boolean{
  val root=rootInActiveWindow?:return false
  fun visit(n:AccessibilityNodeInfo):Boolean{if(n.isScrollable&&n.performAction(id))return true;for(i in 0 until n.childCount){val c=n.getChild(i);if(c!=null&&visit(c))return true};return false}
  val ok=visit(root);root.recycle();return ok
 }
 private fun swipe(d:String):String{
  if(Build.VERSION.SDK_INT<24)return "سوایپ پشتیبانی نمی‌شود."
  val w=resources.displayMetrics.widthPixels.toFloat();val h=resources.displayMetrics.heightPixels.toFloat();val x=w/2;val y=h/2
  val coords=when(d.lowercase()){"up"->floatArrayOf(x,y+h*.22f,x,y-h*.22f);"down"->floatArrayOf(x,y-h*.22f,x,y+h*.22f);"left"->floatArrayOf(x+w*.22f,y,x-w*.22f,y);"right"->floatArrayOf(x-w*.22f,y,x+w*.22f,y);else->return "جهت سوایپ مشخص نیست."}
  val p=Path().apply{moveTo(coords[0],coords[1]);lineTo(coords[2],coords[3])}
  val g=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(p,0,350)).build()
  return if(dispatchGesture(g,null,null)) "سوایپ انجام شد." else "اندروید حرکت را نپذیرفت."
 }
 companion object{
  @Volatile var instance:JarvisAccessibilityService?=null;private set
  @Volatile var lastSnapshot:String="";private set
  @Volatile var lastEvent:String="";private set
  fun isEnabled(c:Context):Boolean{val e=Settings.Secure.getString(c.contentResolver,Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)?:return false;return e.contains(c.packageName+"/"+JarvisAccessibilityService::class.java.name)}
 }
}