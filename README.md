# Focus

A lightweight, strictly monochrome, logo-free Android launcher built to reduce mindless phone use while keeping every core Android feature intact.

## Download & Install

Grab the signed release APK (`focus-launcher-v*.apk`) directly from the repository's **Releases** tab on GitHub and open it on your Android phone to install.

1. Open **Focus** and tap **Set Focus as default launcher →** on the home screen (or long-press empty space on Home → **Default home app**). You can switch back to another launcher anytime from the same menu.
2. Swipe up (or tap **All apps**) to search and launch apps, and long-press any app to pin up to 8 essentials to Home.
3. *(Optional)* Tap **Enable screen time · Usage access** on Home to enable the daily screen time and unlock counter. On Android 13+, if **Usage access** is grayed out as a restricted setting for sideloaded APKs, open **Android Settings → Apps → Focus → ⋮ → Allow restricted settings**, then return and toggle Usage access on.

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

## Building Locally

Set `JAVA_HOME` to a JDK 17+ or JDK 21 installation (for example, Android Studio's embedded JBR) and ensure `local.properties` points `sdk.dir` to your Android SDK (`compileSdk = 36`, `minSdk = 26`).

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build R8-minified, resource-shrunk release APK
./gradlew assembleRelease

# Run Android Lint
./gradlew lintDebug
```

## Releases

Tagging a semantic version triggers [`.github/workflows/release.yml`](.github/workflows/release.yml) to test, lint, build a signed release APK (`~1.36 MB`), generate a `.sha256` checksum, and attach both to the GitHub Release:

```bash
git tag -a v1.0.1 -m "Focus Launcher v1.0.1"
git push origin v1.0.1
```

If GitHub Actions minutes for private repositories are unavailable, you can build, verify, and publish the signed release directly from Windows using [`scripts/release.ps1`](scripts/release.ps1):

```powershell
.\scripts\release.ps1 -Tag v1.0.1 -VersionCode 2
```
