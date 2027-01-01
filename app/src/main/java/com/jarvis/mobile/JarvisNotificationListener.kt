package com.jarvis.mobile

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * User-enabled notification access. Android requires the user to enable this
 * listener explicitly in system settings; the service cannot grant itself access.
 */
class JarvisNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        instance = this
        publishActiveNotifications()
    }

    override fun onListenerDisconnected() {
        if (instance === this) instance = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn != null) publish(sbn)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        publishActiveNotifications()
    }

    private fun publishActiveNotifications() {
        val items = runCatching { activeNotifications?.toList().orEmpty() }.getOrDefault(emptyList())
        latestSummary = items.takeLast(80).joinToString("\n") { format(it) }
    }

    private fun publish(sbn: StatusBarNotification) {
        val old = latestSummary.lineSequence().filter { it.isNotBlank() }.toMutableList()
        old.add(format(sbn))
        latestSummary = old.takeLast(80).joinToString("\n")
    }

    private fun format(sbn: StatusBarNotification): String {
        val extras = sbn.notification.extras
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
            ?: extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        return "[${sbn.packageName}] ${title}: ${body}".take(1200)
    }

    companion object {
        @Volatile var instance: JarvisNotificationListener? = null
            private set
        @Volatile var latestSummary: String = "هنوز دسترسی اعلان‌ها فعال نشده است."
            private set
    }
}