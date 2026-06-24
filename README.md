# NEBULA Browser

NEBULA is a modern, privacy-focused, and highly dynamic Android web browser built entirely with Kotlin and Jetpack Compose. It is designed to offer a clean, edge-to-edge minimalist UI while packing powerful features like multi-grid browsing, persistent sessions, and a built-in real-time ad blocker.

## 🚀 Features

*   **🛡️ Shield Engine (Ad-Blocker & Tracker Intercept):** A robust built-in ad blocker that actively intercepts advertising networks, cookie popups, and analytics scripts. It includes a live dashboard tracking the number of blocked requests during your session.
*   **🌐 Dynamic Grid Mode:** Why browse one site when you can browse up to four? NEBULA supports single, split, and quad-grid layouts, allowing you to monitor multiple web pages simultaneously.
*   **💾 Persistent Sessions:** Just like your favorite desktop browser, NEBULA remembers your open tabs, active grid positions, and application settings across sessions. When you reopen the app, everything is exactly where you left it.
*   **🌙 Force Dark Mode:** An advanced accessibility feature that injects custom CSS to force a beautiful dark theme on websites that don't natively support it, ensuring maximum eye comfort at night.
*   **🫧 Floating Bubble Navigation:** A completely reimagined navigation system. The floating action bubble provides instant access to Back, Forward, Refresh, and Settings, freeing up your screen real estate for an immersive edge-to-edge experience.
*   **🔔 Active Status Notifications:** Stay informed with active background notifications verifying that the Shield Engine is actively protecting your browsing session.
*   **🔒 Secure & Permissive:** Handles web permissions (Camera, Microphone, Geolocation) securely through native Android prompts, putting you in control of your data.

## 🛠️ Built With

*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose (Material Design 3)
*   **Architecture:** MVVM (Model-View-ViewModel) with `StateFlow`
*   **Persistence:** `SharedPreferences` for session state and Room Database for browsing history.
*   **Core Component:** Custom `WebView` implementation with request interception and DOM manipulation capabilities.

## 👨‍💻 Developer

**BUILT WITH SHARAFAT**  
Portfolio: [https://sharafatportfolio.vercel.app](https://sharafatportfolio.vercel.app)

## 📥 Installation & Setup

1. Clone this repository.
2. Open the project in Android Studio.
3. Sync the Gradle files to download the required dependencies.
4. Build and run the project on an Android device or emulator running API level 26 or higher.
