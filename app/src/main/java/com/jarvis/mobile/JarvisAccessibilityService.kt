package com.jarvis.mobile

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class JarvisAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
    override fun onDestroy() { if (instance === this) instance = null; super.onDestroy() }

    fun runCommand(raw: String): String {
        val command = raw.trim().lowercase()
        if (command.isBlank()) return "فرمان خالی است."
        return when {
            hasAny(command, listOf("برگرد عقب", "برو عقب", "بازگشت", "back")) -> { performGlobalAction(GLOBAL_ACTION_BACK); "به صفحه قبل برگشتم." }
            hasAny(command, listOf("صفحه اصلی", "برو خانه", "هوم", "home")) -> { performGlobalAction(GLOBAL_ACTION_HOME); "به صفحه اصلی رفتم." }
            hasAny(command, listOf("برنامه های اخیر", "برنامه‌های اخیر", "اپ های اخیر", "recent")) -> { performGlobalAction(GLOBAL_ACTION_RECENTS); "برنامه‌های اخیر باز شد." }
            hasAny(command, listOf("اعلان", "نوتیفیکیشن", "notification")) -> { performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS); "پنل اعلان‌ها باز شد." }
            hasAny(command, listOf("تنظیمات سریع", "پنل سریع", "quick settings")) -> { performGlobalAction(GLOBAL_ACTION_QUICK_SETTINGS); "تنظیمات سریع باز شد." }
            hasAny(command, listOf("قفل کن", "قفل صفحه", "lock screen")) && Build.VERSION.SDK_INT >= 28 -> { performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN); "درخواست قفل صفحه انجام شد." }
            command.startsWith("باز کن ") || command.startsWith("اجرا کن ") || command.startsWith("برنامه ") -> openApp(command.removePrefix("باز کن ").removePrefix("اجرا کن ").removePrefix("برنامه ").trim())
            command.startsWith("روی ") && (command.contains(" بزن") || command.contains(" کلیک کن")) -> {
                val target = command.removePrefix("روی ").substringBefore(" بزن").substringBefore(" کلیک کن").trim()
                if (clickText(target)) "روی «$target» زدم." else "متنی با عنوان «$target» در صفحه پیدا نکردم."
            }
            command.startsWith("بنویس ") || command.startsWith("تایپ کن ") -> {
                val value = command.removePrefix("بنویس ").removePrefix("تایپ کن ")
                if (setFocusedText(value)) "متن وارد شد." else "فیلد متنی فعالی پیدا نکردم. ابتدا محل نوشتن را انتخاب کن."
            }
            hasAny(command, listOf("اسکرول پایین", "برو پایین", "پایین برو")) -> { scroll(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD); "صفحه را پایین بردم." }
            hasAny(command, listOf("اسکرول بالا", "برو بالا", "بالا برو")) -> { scroll(AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD); "صفحه را بالا بردم." }
            else -> "این فرمان هنوز پشتیبانی نمی‌شود. فرمان‌های موجود: خانه، عقب، اعلان‌ها، تنظیمات سریع، باز کن کروم، روی جستجو بزن، بنویس سلام."
        }
    }

    private fun openApp(name: String): String {
        val aliases = mapOf("کروم" to "chrome", "گوگل" to "google", "تلگرام" to "telegram", "واتساپ" to "whatsapp", "اینستاگرام" to "instagram", "یوتیوب" to "youtube", "تنظیمات" to "settings", "دوربین" to "camera", "گالری" to "gallery")
        val key = aliases[name] ?: name
        val pm = packageManager
        val app = pm.getInstalledApplications(0).firstOrNull { info ->
            val label = pm.getApplicationLabel(info).toString().lowercase()
            info.packageName.lowercase().contains(key) || label.contains(key)
        } ?: return "برنامه «$name» را پیدا نکردم."
        val launch = pm.getLaunchIntentForPackage(app.packageName) ?: return "امکان اجرای «$name» وجود ندارد."
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(launch)
        return "برنامه «${pm.getApplicationLabel(app)}» باز شد."
    }

    private fun clickText(target: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val nodes = root.findAccessibilityNodeInfosByText(target)
        val node = nodes.firstOrNull { it.isClickable } ?: nodes.firstOrNull()
        val result = node?.performAction(AccessibilityNodeInfo.ACTION_CLICK) == true
        nodes.forEach { it.recycle() }; root.recycle()
        return result
    }
    private fun setFocusedText(value: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val node = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        val args = android.os.Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value) }
        val result = node?.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args) == true
        node?.recycle(); root.recycle()
        return result
    }
    private fun scroll(action: Int): Boolean {
        val root = rootInActiveWindow ?: return false
        fun visit(node: AccessibilityNodeInfo): Boolean {
            if (node.isScrollable && node.performAction(action)) return true
            for (i in 0 until node.childCount) node.getChild(i)?.let { if (visit(it)) return true }
            return false
        }
        val result = visit(root); root.recycle(); return result
    }
    private fun hasAny(value: String, keys: List<String>) = keys.any { value.contains(it) }

    companion object {
        @Volatile var instance: JarvisAccessibilityService? = null
            private set
        fun isEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
            return enabled.contains(context.packageName + "/" + JarvisAccessibilityService::class.java.name)
        }
        fun execute(command: String): String? = instance?.runCommand(command)
    }
}
