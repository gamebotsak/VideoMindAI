# VideoMind AI — Android starter project

This is milestone 0.1.0: a native Android Compose app with Android share-sheet intake and direct public HTTP(S) media downloading.

## What works now
- Native Android application shell.
- Receives shared text links through Android Sharesheet.
- Accepts pasted HTTP/HTTPS URLs.
- Queues direct URL downloads with Android DownloadManager.
- Uses Android's download notification and saves into `Downloads/VideoMind/`.

## Not implemented yet
The local AI pipeline is deliberately not represented as working yet. Whisper transcription, OCR, keyframe/vision analysis, local LLM summarization, optional online AI, persistent transcript history, and post-processing source deletion are future milestones. Do not assume a social-media page URL is a direct downloadable media URL.

## Build an APK without writing code (GitHub Actions)
1. On GitHub, create a new empty repository named `VideoMindAI`.
2. Upload the contents of this ZIP to the repository (the files inside this folder, not the outer folder).
3. Open the repository's **Actions** tab and enable workflows if GitHub asks.
4. Select **Build VideoMind AI APK** and press **Run workflow**.
5. Wait for the run to finish successfully.
6. Open the completed run, scroll to **Artifacts**, and download `VideoMindAI-debug-apk`.
7. Extract the downloaded ZIP. Install `app-debug.apk` on your Android phone. Android may ask you to allow installation from the browser or file manager you used.

A push to the main/master branch also triggers a build.

## Build locally
Requires Android SDK, JDK 17 and Gradle 8.9:
`gradle assembleDebug`

APK output:
`app/build/outputs/apk/debug/app-debug.apk`

## Important
This debug APK is for personal testing. A public Play Store release needs a signed release build, privacy disclosures, and platform-policy review. Download only media you own or are authorized to download. Platform terms and DRM may prohibit extraction.
