# Focus

A lightweight, strictly monochrome, logo-free Android launcher built to reduce mindless phone use while keeping every core Android feature intact.

## Design Principles

- **Zero color, zero logos**: Pure achromatic OLED Black (`#000000`) and Paper White (`#FFFFFF`) themes with text-only app rows—no app icons, badges, wallpaper bleed, or visual hooks.
- **Zero network access**: Declares no `INTERNET` permission. Everything stays on-device.
- **Friction where it helps, speed when you know what you need**:
  - Clean home screen with clock, date, optional battery %, optional daily usage summary, and up to 8 pinned essentials.
  - Search-first app drawer (`All apps`) with optional auto-opened keyboard, smart ranking (exact, prefix, word-boundary, acronym/initials, substring), and optional single-match auto-launch.
  - Subtle, opt-in daily screen time and unlock counter powered by Android `UsageStatsManager`.
- **Full Android compatibility**:
  - Standard `ROLE_HOME` default launcher integration (and one-tap access to Android Home Settings to switch back anytime).
  - Direct links to System Clock, Calendar, Phone, Camera, Digital Wellbeing, and Device Settings.
  - App shortcuts, App Info, and direct uninstall from long-press sheets.
  - Work Profile pause/resume support and Android 15+ Private Space isolation (`ACCESS_HIDDEN_PROFILES`).

## Building

Set `JAVA_HOME` to a JDK 17+ or JDK 21 installation (for example, Android Studio's embedded JBR) and ensure `local.properties` points `sdk.dir` to your Android SDK (`compileSdk = 36`, `minSdk = 26`).

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build minified, resource-shrunk release APK
./gradlew assembleRelease

# Run Android Lint
./gradlew lintDebug
```

## Installing & Setting as Default Launcher

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

Open **Focus**, tap **Set Focus as default launcher →** on the home screen (or open **Settings → Default home app** via long-press on the home screen), and select **Focus**. You can switch back to another launcher anytime from **Settings → Default home app**.

To enable the optional daily screen time and unlock counter, tap **Enable screen time · Usage access** on the home screen (or in **Settings**) and grant **Usage access** for **Focus**.
