param(
    [Parameter(Mandatory = $true)]
    [ValidatePattern('^v\d+\.\d+\.\d+([-.+][A-Za-z0-9.]+)?$')]
    [string]$Tag,

    [Parameter(Mandatory = $false)]
    [int]$VersionCode = 0
)

$ErrorActionPreference = "Stop"

$repoRoot = Resolve-Path (Join-Path $PSScriptRoot "..")
Set-Location $repoRoot

$jbrPath = "C:\Program Files\Android\Android Studio\jbr"
if ((-not $env:JAVA_HOME -or -not (Test-Path $env:JAVA_HOME)) -and (Test-Path $jbrPath)) {
    $env:JAVA_HOME = $jbrPath
}
if ($env:JAVA_HOME -and (Test-Path (Join-Path $env:JAVA_HOME "bin"))) {
    $env:PATH = "$(Join-Path $env:JAVA_HOME 'bin');$env:PATH"
}

$versionName = $Tag.TrimStart('v')
$gradleArgs = @(
    "testDebugUnitTest",
    "lintDebug",
    "assembleRelease",
    "-PversionName=$versionName",
    "--no-daemon",
    "--console=plain"
)
if ($VersionCode -gt 0) {
    $gradleArgs += "-PversionCode=$VersionCode"
}

& .\gradlew.bat @gradleArgs
if ($LASTEXITCODE -ne 0) {
    throw "Gradle build/test/lint failed with exit code $LASTEXITCODE"
}

$signedApk = Join-Path $repoRoot "app\build\outputs\apk\release\app-release.apk"
if (-not (Test-Path $signedApk)) {
    throw "Signed APK not found at $signedApk. Ensure .signing/signing.properties or ANDROID_KEYSTORE_* env vars are configured."
}

$sdkRoot = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } elseif ($env:ANDROID_SDK_ROOT) { $env:ANDROID_SDK_ROOT } else { "$env:LOCALAPPDATA\Android\Sdk" }
$apksigner = Join-Path $sdkRoot "build-tools\36.0.0\apksigner.bat"
if (-not (Test-Path $apksigner)) {
    $foundSigner = Get-ChildItem (Join-Path $sdkRoot "build-tools") -Recurse -Filter "apksigner.bat" -ErrorAction SilentlyContinue |
        Sort-Object FullName -Descending |
        Select-Object -First 1
    if (-not $foundSigner) { throw "apksigner.bat not found under $sdkRoot\build-tools" }
    $apksigner = $foundSigner.FullName
}

$distDir = Join-Path $repoRoot "dist"
New-Item -ItemType Directory -Force -Path $distDir | Out-Null
$outApk = Join-Path $distDir "focus-launcher-$Tag.apk"
$shaFile = Join-Path $distDir "focus-launcher-$Tag.apk.sha256"

Copy-Item -Force $signedApk $outApk
& $apksigner verify --print-certs $outApk
if ($LASTEXITCODE -ne 0) {
    throw "apksigner verification failed for $outApk"
}

$hash = (Get-FileHash -Path $outApk -Algorithm SHA256).Hash.ToLowerInvariant()
[IO.File]::WriteAllText($shaFile, "$hash  focus-launcher-$Tag.apk`n", [System.Text.UTF8Encoding]::new($false))

$existingTag = git tag -l $Tag
if (-not $existingTag) {
    git tag -a $Tag -m "Focus Launcher $Tag"
}
git push origin $Tag

$notesFile = Join-Path $distDir "release-notes-$Tag.md"
$notes = @"
Minimalist, strictly monochrome, logo-free Android launcher (``Focus $Tag``).

### Install on Android
1. Download ``focus-launcher-$Tag.apk`` on your phone and open it to install (allow **Install unknown apps** if prompted).
2. Open **Focus** and tap **Set Focus as default launcher →** (you can switch back anytime under **Settings → Default home app**).
3. *(Optional)* To enable the subtle daily screen time and unlock counter, tap **Enable screen time · Usage access** on Home. On Android 13+, if Usage Access is grayed out as a restricted setting, open **Android Settings → Apps → Focus → ⋮ → Allow restricted settings**, then enable Usage Access.

**APK SHA-256:** ``$hash``
"@
[IO.File]::WriteAllText($notesFile, $notes, [System.Text.UTF8Encoding]::new($false))

try {
    $prevPref = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    gh release view $Tag *> $null
    $exists = ($LASTEXITCODE -eq 0)
    $ErrorActionPreference = $prevPref

    if ($exists) {
        gh release upload $Tag $outApk $shaFile --clobber
    } else {
        gh release create $Tag $outApk $shaFile --title "Focus $Tag" --notes-file $notesFile
    }
} finally {
    if (Test-Path $notesFile) { Remove-Item -Force $notesFile }
}
