# Nightly Duas (Android)

Rings an alarm every night for 7 nights (29 Nov to 5 Dec 2026) at your chosen time (default 22:00) to recite 6 duas. Tick each dua as you recite it. When all 6 are ticked for a night, that night's alarm stops. Works in the background and after a reboot.

## Install on your phone
1. Install Android Studio on your computer and open this folder (File > Open).
2. Let Gradle sync (it downloads what it needs).
3. On your phone: Settings > About phone > tap Build number 7 times, then Settings > Developer options > turn on USB debugging.
4. Connect the phone by USB, accept the prompt on the phone, pick the phone at the top of Android Studio and press Run.
5. Open the app, allow notifications, then tap "Test sound" and set your alarm volume.

To get an APK file instead: Build > Build Bundle(s) / APK(s) > Build APK(s), then copy app/build/outputs/apk/debug/app-debug.apk to the phone and open it.

## Phone settings that keep the alarm reliable
- Allow notifications and allow full screen notifications for the app.
- Turn off battery optimisation for the app (Settings > Apps > Nightly Duas > Battery > Unrestricted). Some brands (Xiaomi, Oppo, Vivo, Realme) also need Autostart enabled.
- The alarm uses the phone's alarm volume. Do not leave it at zero.
- Do not force-stop the app. Reopen it once if you do.

## Files
- MainActivity.kt: the screen and tick list
- Scheduler.kt: sets the next alarm (setAlarmClock, works in Doze)
- Notifier.kt: alarm-sound notification that repeats until tapped
- Receivers.kt: alarm and reboot handlers
- Store.kt, Duas.kt: saved ticks/time and the duas text
