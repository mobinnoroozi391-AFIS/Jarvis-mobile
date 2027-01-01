# JARVIS Mobile

A clean Android-first foundation for the JARVIS personal assistant.

## Project principles

- Android application built with Kotlin and Jetpack Compose.
- Persian (RTL) and English interface support.
- Local-first inference: the app must not silently send prompts or personal data to cloud APIs.
- Cloud providers remain disabled until explicitly configured and enabled by the user.
- A shared model-session layer is responsible for model readiness and chat inference; UI status must reflect the actual session state.
- Clear separation between UI, domain logic, model runtime, storage, and device capabilities.
- Graceful error handling: model/runtime failures must not crash the application.

## Current status

This repository is the clean JARVIS Mobile project. The initial commit establishes the Android project structure. Model runtime integration, encrypted memory, voice, device actions, and cross-device synchronization will be added in separately testable stages.

## Build

Open the project in Android Studio and allow Gradle sync. Build the debug APK with:

```bash
./gradlew assembleDebug
```

On Windows:

```powershell
.gradlew.bat assembleDebug
```
