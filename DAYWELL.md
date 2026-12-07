# Daywell — daily life companion

Daywell combines hydration tracking, smart reminders, daily tasks and habit progress in a single native Android app.

## Features
- Water dashboard with a configurable daily target, quick-add amounts and drink history
- Configurable hydration reminder window and interval; reminders stop after the daily target is reached
- Tasks with notes, priorities, due date/time and local notifications
- Today, Tasks, Insights and Settings screens
- Weekly progress and hydration streak insights
- Offline-first Room database; no account, ads, analytics or cloud dependency

## Source and build
The Android module is provided in daywell-source.zip. Extract it into the repository root; it adds :daywell and updates settings.gradle.kts while preserving the existing :app module.

GitHub Actions runs unit tests and builds daywell-debug.apk. It requires JDK 21, Android SDK API 36 and Gradle 9.9.3.
