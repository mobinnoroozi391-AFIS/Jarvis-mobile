package com.jarvis.mobile
import org.json.JSONArray
import org.json.JSONObject

data class JarvisAction(val name:String,val target:String="",val text:String="",val value:Int=0)

class LocalCommandPlanner(private val engine:LocalLlmEngine) {
 suspend fun plan(command:String):List<JarvisAction> {
  val prompt="""تو عامل کنترل گوشی اندرویدی هستی. فرمان فارسی کاربر را به حداکثر 5 اقدام از فهرست زیر تبدیل کن. فقط JSON معتبر بده: {"actions":[{"name":"...","target":"","text":"","value":0}]}
اقدام‌ها: home, back, recents, notifications, quick_settings, lock, launch_app(target=نام برنامه), click_text(target=متن عنصر), long_click_text(target=متن عنصر), type_text(text=متن), scroll(value=1 پایین یا -1 بالا), swipe(target=up/down/left/right), dial(target=شماره), sms_compose(target=شماره,text=متن), open_url(target=آدرس), set_alarm(value=ساعت,text=دقیقه), set_timer(value=ثانیه), open_settings, wifi_settings, bluetooth_settings, camera, volume_up, volume_down, mute, media_play_pause.
برای تماس فقط شماره‌گیر را باز کن. پیامک را فقط در صفحه پیش‌نویس باز کن و ارسال نکن. خرید، پرداخت، حذف، ارسال پیام یا پست، تغییر رمز و کار حساس غیرقابل‌برگشت ممنوع است. اگر فرمان پشتیبانی نمی‌شود actions خالی بده.
فرمان: $command"""
  val output=StringBuilder()
  engine.reply(prompt){ output.append(it) }
  val raw=output.toString()
  val start=raw.indexOf('{'); val end=raw.lastIndexOf('}')
  if(start<0 || end<=start) return emptyList()
  val array=JSONObject(raw.substring(start,end+1)).optJSONArray("actions") ?: JSONArray()
  val allowed=setOf("home","back","recents","notifications","quick_settings","lock","launch_app","click_text","long_click_text","type_text","scroll","swipe","dial","sms_compose","open_url","set_alarm","set_timer","open_settings","wifi_settings","bluetooth_settings","camera","volume_up","volume_down","mute","media_play_pause")
  return buildList { for(i in 0 until minOf(array.length(),5)) { val o=array.optJSONObject(i) ?: continue; val n=o.optString("name").lowercase(); if(n in allowed) add(JarvisAction(n,o.optString("target"),o.optString("text"),o.optInt("value"))) } }
 }
}
