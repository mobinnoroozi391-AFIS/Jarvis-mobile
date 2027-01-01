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
            id = "gemma-270m",
            name = "Gemma 3 270M",
            description = "سبک‌ترین گزینه برای چت ساده و کارهای کوتاه",
            tier = "اقتصادی • گوشی ضعیف",
            fileName = "gemma3-270m-it-q8.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/gemma-3-270m-it/resolve/main/gemma3-270m-it-q8.litertlm",
            sizeLabel = "حدود 304 MB",
            minRamGb = 3,
            licenseNote = "نیازمند پذیرش شرایط مجوز Gemma در Hugging Face"
        ),
        LocalModel(
            id = "gemma-1b",
            name = "Gemma 3 1B",
            description = "تعادل بهتر بین کیفیت پاسخ و مصرف حافظه",
            tier = "متعادل • میان‌رده",
            fileName = "gemma3-1b-it-int4.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/Gemma3-1B-IT/resolve/main/gemma3-1b-it-int4.litertlm",
            sizeLabel = "حدود 584 MB",
            minRamGb = 4,
            licenseNote = "نیازمند پذیرش شرایط مجوز Gemma در Hugging Face"
        ),
        LocalModel(
            id = "gemma-4-e2b",
            name = "Gemma 4 E2B",
            description = "مدل قوی‌تر با توانایی‌های چندوجهی؛ نیازمند فضای زیاد",
            tier = "پیشرفته • پرچمدار موبایل",
            fileName = "gemma-4-E2B-it.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm",
            sizeLabel = "حدود 2.48 GB",
            minRamGb = 8,
            licenseNote = "مجوز Apache 2.0"
        ),
        LocalModel(
            id = "phi-4-mini",
            name = "Phi-4 Mini",
            description = "مدل استدلالی قدرتمند؛ دانلود و اجرای سنگین",
            tier = "سنگین • دستگاه قدرتمند",
            fileName = "Phi-4-mini-instruct_multi-prefill-seq_q8_ekv4096.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/Phi-4-mini-instruct/resolve/main/Phi-4-mini-instruct_multi-prefill-seq_q8_ekv4096.litertlm",
            sizeLabel = "حدود 3.91 GB",
            minRamGb = 12,
            licenseNote = "مجوز MIT"
        )
    )
}
