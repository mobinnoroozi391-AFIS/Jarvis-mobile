package com.jarvis.mobile

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

object JarvisUpdater {
    private const val RELEASE_URL = "https://api.github.com/repos/mobinnoroozi391-AFIS/Jarvis-mobile/releases/tags/mobile-latest"
    private const val APK_NAME = "app-debug.apk"
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(2, TimeUnit.MINUTES)
        .build()

    suspend fun checkAndPrepare(context: Context): String = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(RELEASE_URL)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext "بررسی به‌روزرسانی ناموفق بود: HTTP ${response.code}"
                val release = JSONObject(response.body?.string().orEmpty())
                val versionMatch = Regex("versionCode\\s*=\\s*(\\d+)").find(release.optString("body"))
                    ?: return@withContext "نسخه منتشرشده شماره نسخه معتبر ندارد."
                val remoteVersion = versionMatch.groupValues[1].toLong()
                val currentVersion = if (Build.VERSION.SDK_INT >= 28) {
                    context.packageManager.getPackageInfo(context.packageName, 0).longVersionCode
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.getPackageInfo(context.packageName, 0).versionCode.toLong()
                }
                if (remoteVersion <= currentVersion) return@withContext "JARVIS به‌روز است."
                val assets = release.getJSONArray("assets")
                var asset: JSONObject? = null
                for (i in 0 until assets.length()) {
                    val candidate = assets.getJSONObject(i)
                    if (candidate.optString("name") == APK_NAME) { asset = candidate; break }
                }
                val apkAsset = asset ?: return@withContext "نسخه جدید پیدا شد، اما فایل APK منتشر نشده است."
                val downloadUrl = apkAsset.optString("browser_download_url")
                if (downloadUrl.isBlank()) return@withContext "آدرس دانلود نسخه جدید معتبر نیست."
                val apk = File(context.cacheDir, "updates/jarvis-update.apk")
                apk.parentFile?.mkdirs()
                val download = Request.Builder().url(downloadUrl).build()
                client.newCall(download).execute().use { fileResponse ->
                    if (!fileResponse.isSuccessful) return@withContext "دانلود به‌روزرسانی ناموفق بود: HTTP ${fileResponse.code}"
                    val body = fileResponse.body ?: return@withContext "فایل به‌روزرسانی خالی است."
                    body.byteStream().use { input -> apk.outputStream().use { output -> input.copyTo(output) } }
                }
                val digest = apkAsset.optString("digest")
                if (digest.startsWith("sha256:")) {
                    val actual = MessageDigest.getInstance("SHA-256").digest(apk.readBytes())
                        .joinToString("") { "%02x".format(it) }
                    if (!actual.equals(digest.removePrefix("sha256:"), ignoreCase = true)) {
                        apk.delete()
                        return@withContext "اعتبارسنجی فایل به‌روزرسانی ناموفق بود؛ نصب لغو شد."
                    }
                }
                withContext(Dispatchers.Main) { openInstaller(context, apk) }
                "نسخه جدید دانلود شد؛ پنجره نصب Android را تکمیل کن."
            }
        } catch (t: Throwable) {
            "بررسی به‌روزرسانی انجام نشد: ${t.message ?: "خطای نامشخص"}"
        }
    }

    private fun openInstaller(context: Context, apk: File) {
        if (Build.VERSION.SDK_INT >= 26 && !context.packageManager.canRequestPackageInstalls()) {
            val settings = Intent(
                android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settings)
            return
        }
        val uri = FileProvider.getUriForFile(context, context.packageName + ".updates", apk)
        val install = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(install)
    }
}
