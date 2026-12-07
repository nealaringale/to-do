# Daywell — daily life companion

Daywell combines hydration tracking, smart reminders, daily tasks and habit progress in one native Android application.

## Features
- Water dashboard with a configurable daily target, quick-add amounts and drink history
- Configurable hydration reminder window and interval; reminders stop once the daily target is reached
- Tasks with notes, priorities, due dates and local notifications
- Today, Tasks, Insights and Settings screens
- Weekly progress and hydration streak insights
- Offline-first Room database; no account, ads, analytics or cloud dependency

## Source and build
The Android module source is stored in four Base64 text pieces: daywell-source.b64.00 through daywell-source.b64.03. The GitHub Actions workflow joins and decodes these pieces, extracts the :daywell module and updated settings.gradle.kts, then runs unit tests and the Android debug build.

The workflow requires JDK 21, Android SDK API 36 and Gradle 9.9.3. On success, the APK is uploaded as the daywell-debug-apk Actions artifact for 14 days.


CI uses android-actions/setup-android v4, which no longer requests Google's retired SDK 'tools' package.
