package com.jarvis.mobile

data class LocalModel(
    val id: String,
    val name: String,
    val description: String,
    val tier: String,
    val fileName: String,
    val downloadUrl: String,
    val sizeLabel: String,
    val minRamGb: Int,
    val licenseNote: String
)

object ModelCatalog {
    val all = listOf(
        LocalModel(
            id = "qwen3-06b",
            name = "Qwen3 0.6B INT4",
            description = "مدل استدلالی جمع‌وجور؛ بهترین نقطه شروع برای گوشی‌های معمولی",
            tier = "سبک • گوشی اقتصادی",
            fileName = "qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/Qwen3-0.6B-int4/resolve/main/qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm",
            sizeLabel = "حدود 347 MB",
            minRamGb = 4,
            licenseNote = "Apache 2.0 • دانلود عمومی"
        ),
        LocalModel(
            id = "qwen3-17b",
            name = "Qwen3 1.7B INT4",
            description = "کیفیت بالاتر در استدلال، کدنویسی و پاسخ‌های عمومی",
            tier = "متعادل • میان‌رده قوی",
            fileName = "Qwen3-1.7B_dynamic_wi4b32_afp32.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/Qwen3-1.7B/resolve/main/Qwen3-1.7B_dynamic_wi4b32_afp32.litertlm",
            sizeLabel = "حدود 977 MB",
            minRamGb = 8,
            licenseNote = "Apache 2.0 • دانلود عمومی"
        ),
        LocalModel(
            id = "gemma4-e2b",
            name = "Gemma 4 E2B",
            description = "مدل پیشرفته چندوجهی از خانواده Gemma؛ مناسب گوشی‌های پرچمدار",
            tier = "پیشرفته • پرچمدار",
            fileName = "gemma-4-E2B-it.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm",
            sizeLabel = "حدود 2.48 GB",
            minRamGb = 12,
            licenseNote = "Apache 2.0 • دانلود عمومی"
        ),
        LocalModel(
            id = "phi4-mini",
            name = "Phi-4 Mini",
            description = "مدل قوی برای استدلال و مسائل پیچیده؛ به حافظه و فضای زیادی نیاز دارد",
            tier = "سنگین • دستگاه بسیار قدرتمند",
            fileName = "Phi-4-mini-instruct_multi-prefill-seq_q8_ekv4096.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/Phi-4-mini-instruct/resolve/main/Phi-4-mini-instruct_multi-prefill-seq_q8_ekv4096.litertlm",
            sizeLabel = "حدود 3.91 GB",
            minRamGb = 12,
            licenseNote = "MIT • دانلود عمومی"
        )
    )
}
