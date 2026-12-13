# Daywell 1.1.0

Daywell is a private, offline-first daily companion for hydration, task reminders and focused work.

## Task system
- Task inbox with All, Today, Upcoming, Inbox, Overdue and Done views.
- Notes and low, normal or high priority.
- Create and edit due dates and times with native Android date/time pickers.
- Task reminders at the due time, 5 minutes, 15 minutes or 1 hour before.
- Notification actions: complete the task or snooze it for 10 minutes.
- Repeat tasks daily, on weekdays, weekly or monthly; the next occurrence is created when the current one is completed.
- Pending task alarms are restored when Daywell opens and after device reboot.

## Focus
- Pomodoro: 25-minute focus sessions, 5-minute short breaks and 15-minute long breaks after four completed rounds.
- Deep-work countdowns: 30, 50 or 90 minutes.
- Flowtime: open-ended count-up sessions.
- Link focus sessions to an open task.
- Pause, resume and reset controls; countdown alarms continue when the app is in the background.
- Focus sessions are saved locally and appear in Focus and Insights.

## Hydration
- Quick logging, custom amounts and drink presets.
- Editable daily water target.
- Configurable reminder interval and active hours.
- Water history, weekly progress and streak tracking.

## Privacy and compatibility
- Tasks, hydration records and focus sessions use a local Room database.
- No account, ads, analytics or cloud dependency.
- Room migration from database version 1 to 2 preserves existing tasks and water logs.
- Android 8.0 (API 26) and newer.

## Build
```bash
gradle :daywell:testDebugUnitTest :daywell:assembleDebug
```
The debug APK is generated at `daywell/build/outputs/apk/debug/daywell-debug.apk`.

## Open-source references
Daywell's implementation is original. Feature selection and interaction patterns were informed by:
- [Super Productivity](https://github.com/super-productivity/super-productivity) for task-linked focus and time tracking.
- [Goodtime](https://github.com/adrcotfas/Goodtime) for Pomodoro and Flowtime modes.
- [Taskfern](https://github.com/riyadmondol2006/Taskfern) for Android task and reminder workflows.

No source code, icons or branded assets from these projects are copied into Daywell.
