package com.jarvis.mobile

import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import java.io.File

class LocalLlmEngine {
    private var engine: Engine? = null
    private var conversation: com.google.ai.edge.litertlm.Conversation? = null
    private var loadedPath: String? = null

    suspend fun load(file: File) = withContext(Dispatchers.IO) {
        close()
        val next = Engine(EngineConfig(modelPath = file.absolutePath, backend = Backend.CPU()))
        next.initialize()
        engine = next
        conversation = next.createConversation()
        loadedPath = file.absolutePath
    }

    suspend fun reply(prompt: String, onText: (String) -> Unit) {
        val active = conversation ?: error("ابتدا یک مدل محلی را انتخاب و بارگذاری کن.")
        withContext(Dispatchers.IO) {
            active.sendMessageAsync(prompt).collect { message ->
                onText(message.toString())
            }
        }
    }

    fun isLoaded(file: File) = loadedPath == file.absolutePath

    fun close() {
        try { conversation?.close() } catch (_: Exception) {}
        try { engine?.close() } catch (_: Exception) {}
        conversation = null
        engine = null
        loadedPath = null
    }
}
