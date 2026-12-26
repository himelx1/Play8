# Play8 — Modern Android Video Player

A sleek, glassmorphic dark-theme Android video player (Android 8.0+ / API 26+) built with **Kotlin**, **Jetpack Compose**, **Media3 (ExoPlayer)**, **Room**, and **BiometricPrompt**.

## Features Included
- **Modern UI:** Translucent glassmorphic dark interface with Electric Cyan / Teal accents.
- **Gestures:** Vertical swipe for brightness (left) & volume (right), horizontal swipe to seek, double-tap ±10s skip, long-press 2× speed, and pinch-to-zoom.
- **Player Controls:** Aspect ratio modes (`Fit`, `Fill`, `Stretch`, `16:9`), speed menu (`0.25×`–`4×`), touch lock, Picture-in-Picture (PiP), screen rotation, and background audio-only mode.
- **Subtitles & Audio:** Auto-loads sidecar `.srt`/`.ass`/`.vtt` files, manual subtitle file picker, subtitle styling (size, color, background opacity, vertical offset, sync delay), and multi-audio track switching for dual-audio MKVs.
- **Library & Organization:** Folder view, All Videos view with search & sort, Continue Watching with auto-resume positions, Favorites, custom Playlists, and direct network stream URL playback (`.m3u8`/HTTP).
- **Private Vault:** PIN & biometric-protected hidden vault using app-private storage.

## How to Build the APK Automatically on GitHub (No Android Studio Needed)
1. Create a new repository on GitHub.
2. Unzip `Play8-android.zip` and upload/push all files (make sure the `.github` folder is included!) to the `main` branch.
3. Open the **Actions** tab on GitHub. GitHub will automatically run **Build Play8 APK**. When it finishes (~3–5 minutes), click the workflow run and download **Play8-debug-apk** under **Artifacts**.
