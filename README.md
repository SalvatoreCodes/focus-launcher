# Focus

A lightweight, strictly monochrome, logo-free Android launcher built to reduce mindless phone use while keeping every core Android feature intact.

## Download & Install

Grab the signed release APK (`focus-launcher-v*.apk`) directly from the repository's **Releases** tab on GitHub and open it on your Android phone to install.

1. Open **Focus**, long-press the empty home screen to open **Settings**, and tap **Default home app** to set **Focus** as your launcher (you can switch back anytime from the same menu).
2. On the Home screen:
   - Shows **only** time (tap to open Clock), date (tap to open Calendar), a monochrome **flashlight** icon on the bottom-left (tap to toggle torch), and a monochrome **camera** icon on the bottom-right (tap to open Camera).
   - **Slide right → left**: opens **All apps** (search-first drawer).
   - **Slide down → up**: opens **Google**.
   - **Slide left → right**: opens your chosen **note-taking app** (prefers **AFFiNE** when installed, and prompts you to choose an app the first time).
   - **Long-press**: opens **Settings**.
3. **Mind Exercises & App Timers (15 / 30 / 60 min)**:
   - Open **Settings → App Timers → Timed apps** (or long-press any app in **All apps** → **Enable time prompt**) to pick which apps require a timer before opening.
   - Before prompting for **15**, **30**, or **60 minutes**, Focus challenges you with a short **Mind Exercise** (configurable under **Settings → Mind Exercises**: **Easy / Medium / Hard**, across **Math**, **Sudoku**, **Visual patterns**, **Number patterns**, **Memory**, **Reading comprehension**, **Words**, and **Logic puzzles**, with a **Test an exercise** practice option).
   - Enable **Settings → App Timers → Recents guard** (**Accessibility → Focus App Guard**, `canRetrieveWindowContent="false"`) so timed apps opened via **Recents** or notifications are also gated and cannot bypass the challenge/timer. On Android 13+ sideloaded installs, tap **Settings → App Timers → Allow restricted settings** (**App info → ⋮ → Allow restricted settings**) once beforehand.
   - Grant **Display over other apps** under **Settings → App Timers → Auto-close permission** so Focus can automatically close the app and bring you back to Focus Home when time runs out.

## Design Principles

- **Zero color, zero logos**: Pure achromatic OLED Black (`#000000`) and Paper White (`#FFFFFF`) themes with text-only app rows—no app icons, badges, wallpaper bleed, or visual hooks.
- **Zero network or camera permissions**: Declares no `INTERNET` or `CAMERA` permission (`CameraManager.setTorchMode` toggles the flashlight without needing camera access).
- **Intentional app sessions**: Selected apps prompt with a short mind exercise, then ask for **15**, **30**, or **60 minutes**, and automatically close back to Focus Home when the timer completes (without interrupting active phone calls).
- **Search-first drawer & Private Space privacy**:
  - Optional auto-opened keyboard and single-match auto-launch, ranked across exact, prefix, word-boundary, acronym/initials, and substring tiers.
  - **Private Space isolation**: Hidden apps in Android 15+ Private Space never appear in the drawer or regular search results—only when you explicitly search `private` or `private space` (with optional always-show toggle in Settings).
- **Full Android compatibility**:
  - Standard `ROLE_HOME` default launcher integration.
  - Direct links to System Clock, Calendar, Camera, Google, Digital Wellbeing, and Device Settings.
  - App shortcuts, App Info, and direct uninstall from long-press sheets in **All apps**, plus Work Profile pause/resume support.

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

Tagging a semantic version triggers [`.github/workflows/release.yml`](.github/workflows/release.yml) to test, lint, build a signed release APK, generate a `.sha256` checksum, and attach both to the GitHub Release:

```bash
git tag -a v1.3.1 -m "Focus Launcher v1.3.1"
git push origin v1.3.1
```

If GitHub Actions minutes for private repositories are unavailable, you can build, verify, and publish the signed release directly from Windows using [`scripts/release.ps1`](scripts/release.ps1):

```powershell
.\scripts\release.ps1 -Tag v1.3.1 -VersionCode 5
```
