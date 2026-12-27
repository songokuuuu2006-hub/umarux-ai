# UMARUX AI — Native Android

This branch adds a native Android app built with Kotlin and Jetpack Compose. It is **not a WebView/PWA wrapper**.

## Build
GitHub Actions runs the Android build on every push to `android-native-v1`, or manually from Actions → Build UMARUX AI Android APK. Download the `UMARUX-AI-debug` artifact after the run completes.

## Backend
The app sends chat requests to the existing Netlify Function:
`https://umarux-ai.netlify.app/.netlify/functions/chat`

The Gemini API key stays on the server in the Netlify environment variable `GEMINI_API_KEY`; it is never bundled into the APK.

## App details
- Package: `com.umarux.ai`
- Minimum Android: 6.0 (API 23)
- Version: 1.0.0
- Native Compose chat interface, language selector, local conversation history, and share action.
