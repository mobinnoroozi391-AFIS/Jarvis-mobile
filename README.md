# JARVIS Mobile

A Persian-first Android personal-assistant UI prototype built with Kotlin and Jetpack Compose.

## What is included

- Native Android app (not just a website wrapper).
- Persian-first, right-to-left interface with Home, Chat, Capabilities, and Profile screens.
- Dark futuristic visual system with cyan/blue accents.
- Feature previews for AI models, voice, device control, memory, multi-device sync, tasks, files, and API providers.
- Clear status labels: integrations shown as inactive are UI previews only and do not perform those actions.
- No prompts are sent to a cloud provider in this prototype.

## Download the Android APK

Open the repository's Actions tab, choose the latest successful Android build or Build JARVIS Mobile APK run, then download the JARVIS-Mobile-debug artifact. Extract the ZIP and install app-debug.apk on Android. You may need to allow installation from your browser or file manager.

## Build locally

Requirements: JDK 17, Android SDK 35, and Gradle 8.11+ (the CI uses the repository's Android Gradle configuration).

```bash
gradle --no-daemon :app:assembleDebug
```

APK output:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Current limitations

This is the first installable UI preview. Chat inference, voice recognition/synthesis, AI provider configuration, encrypted memory sync, device pairing, and device-control actions are not connected yet. Android permissions and security prompts must be respected when those capabilities are implemented.
