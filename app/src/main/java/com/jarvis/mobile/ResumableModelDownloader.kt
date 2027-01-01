package com.jarvis.mobile

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ResumableModelDownloader(context: Context) {
    private val directory = File(context.filesDir, "local-models").apply { mkdirs() }
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .followRedirects(true)
        .build()

    fun modelFile(model: LocalModel) = File(directory, model.fileName)
    fun partialFile(model: LocalModel) = File(directory, "${model.fileName}.part")
    fun isInstalled(model: LocalModel) = modelFile(model).let { it.exists() && it.length() > 0L }

    suspend fun download(model: LocalModel, onProgress: (Long, Long) -> Unit) {
        val target = modelFile(model)
        val partial = partialFile(model)
        var offset = partial.takeIf { it.exists() }?.length() ?: 0L
        val requestBuilder = Request.Builder().url(model.downloadUrl).get()
        if (offset > 0L) requestBuilder.header("Range", "bytes=$offset-")
        val response = awaitResponse(client.newCall(requestBuilder.build()))
        response.use { res ->
            if (!res.isSuccessful) throw IOException("HTTP ${res.code}: دریافت مدل ممکن نشد")
            val append = offset > 0L && res.code == 206
            if (offset > 0L && !append) {
                // The server ignored Range: restart cleanly instead of corrupting the model.
                partial.delete()
                offset = 0L
            }
            val body = res.body ?: throw IOException("پاسخ دانلود خالی است")
            val total = res.header("Content-Range")?.substringAfterLast('/')?.toLongOrNull()
                ?: body.contentLength().takeIf { it >= 0L }?.plus(if (append) offset else 0L)
                ?: -1L
            withContext(Dispatchers.IO) {
                body.byteStream().use { input ->
                    FileOutputStream(partial, append).use { output ->
                        val buffer = ByteArray(128 * 1024)
                        var downloaded = if (append) offset else 0L
                        onProgress(downloaded, total)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            downloaded += count
                            onProgress(downloaded, total)
                        }
                        output.fd.sync()
                    }
                }
            }
            if (total > 0L && partial.length() != total) {
                throw IOException("دانلود ناقص ماند؛ ${partial.length()} از $total بایت دریافت شده. با تلاش بعدی از همین نقطه ادامه می‌یابد.")
            }
        }
        if (!partial.exists() || partial.length() < 1024L * 1024L) {
            throw IOException("فایل مدل ناقص یا خالی است؛ بخش دریافت‌شده حفظ شد.")
        }
        if (!partial.renameTo(target)) {
            partial.copyTo(target, overwrite = true)
            partial.delete()
        }
    }

    private suspend fun awaitResponse(call: Call): Response =
        suspendCancellableCoroutine { continuation ->
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(e)
                }
                override fun onResponse(call: Call, response: Response) {
                    if (continuation.isActive) continuation.resume(response) else response.close()
                }
            })
        }
}
