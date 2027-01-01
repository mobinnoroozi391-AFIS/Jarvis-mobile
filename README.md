# JARVIS Mobile

A Persian-first Android personal assistant built with Kotlin and Jetpack Compose.

## Local AI (on-device)

The Android app now includes a downloadable local-model library powered by Google's LiteRT-LM runtime. Model files are not bundled into the APK; users choose and download only the models they want.

### Model catalogue

| Model | Approx. download | Suggested device RAM | Tier |
|---|---:|---:|---|
| Qwen3 0.6B INT4 (no-think) | 347 MB | 4 GB+ | Lightweight |
| Qwen3 1.7B INT4 | 977 MB | 8 GB+ | Balanced |
| Gemma 4 E2B | 2.48 GB | 12 GB+ | Advanced |
| Phi-4 Mini Q8 | 3.91 GB | 12 GB+ | Heavy |

RAM values are conservative recommendations, not hard compatibility guarantees. Actual use depends on Android's available memory, context length, chipset and background apps.

### Download behavior

- Model files are downloaded only after the user taps Download.
- Downloads are stored in the app's private files directory.
- Partial files use a separate `.part` file and HTTP Range requests to resume after network loss or app restart, when the host supports byte ranges.
- If the host ignores a Range request, the downloader safely restarts rather than appending duplicate bytes.
- An incomplete transfer is not marked as installed.
- Models can be selected and loaded independently; inference runs on-device through LiteRT-LM.

### Chat

The chat screen uses the selected local model and LiteRT-LM streaming responses. No cloud API is required for local inference. The app currently uses the CPU backend for broad compatibility.

## Build

- Android Gradle Plugin 8.9.2
- Kotlin 2.0.21
- JDK 17
- LiteRT-LM Android runtime
- Minimum Android API 26

Build a debug APK with:

```bash
gradle assembleDebug
```

## Important notes

- Model downloads require an internet connection; once downloaded, supported models can run offline.
- Large models may fail to load on devices with insufficient free RAM even if their download succeeds.
- The Qwen3 and Gemma model files are hosted by the LiteRT Community on Hugging Face. Review each model's license before use.
- This implementation is an initial local-AI milestone. Device control, voice, shared memory, and cloud-provider failover are separate integrations and are not implied by the local chat feature.
