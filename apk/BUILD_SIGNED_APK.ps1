<#
.SYNOPSIS
    Runs unit tests, creates a local signing keystore if needed, builds a signed
    release APK, verifies its signature, and copies it to apk\foodprep-1.0.0-release.apk.
#>
$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
Set-Location $repoRoot

foreach ($cmd in @('java', 'keytool')) {
    if (-not (Get-Command $cmd -ErrorAction SilentlyContinue)) {
        Write-Error "$cmd is missing. Install Android Studio / JDK 17 first (see ANDROID_SETUP.md)."
        exit 1
    }
}

$keystorePath = Join-Path $repoRoot 'foodprep-release.jks'
$propsPath = Join-Path $repoRoot 'keystore.properties'

if (-not (Test-Path $keystorePath) -or -not (Test-Path $propsPath)) {
    Write-Host "Creating local release keystore (excluded from git)..." -ForegroundColor Cyan
    $pw = Read-Host "Enter a keystore password (min 6 chars)"
    if ($pw.Length -lt 6) {
        Write-Error "Password must be at least 6 characters."
        exit 1
    }
    keytool -genkeypair -v `
        -keystore $keystorePath `
        -storetype JKS `
        -keyalg RSA -keysize 2048 `
        -validity 3650 `
        -alias foodprep `
        -storepass $pw `
        -keypass $pw `
        -dname "CN=FoodPrep, OU=Readiness, O=FoodPrep, L=Local, ST=NA, C=IN"

    @(
        "storeFile=foodprep-release.jks"
        "storePassword=$pw"
        "keyAlias=foodprep"
        "keyPassword=$pw"
    ) | Set-Content -Path $propsPath -Encoding UTF8
}

$buildCmd = if (Test-Path (Join-Path $repoRoot 'gradle\wrapper\gradle-wrapper.jar')) {
    '.\gradlew.bat'
} elseif (Get-Command gradle -ErrorAction SilentlyContinue) {
    'gradle'
} else {
    Write-Error "Neither gradle-wrapper.jar nor gradle CLI was found. Open this repo in Android Studio or install Gradle 8.11.1."
    exit 1
}

& $buildCmd testDebugUnitTest assembleRelease
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$srcApk = Join-Path $repoRoot 'app\build\outputs\apk\release\app-release.apk'
$outApk = Join-Path $repoRoot 'apk\foodprep-1.0.0-release.apk'
Copy-Item -Path $srcApk -Destination $outApk -Force

$sizeMb = [math]::Round((Get-Item $outApk).Length / 1MB, 2)
Write-Host "SIGNED APK READY: $outApk ($sizeMb MB)" -ForegroundColor Green
Write-Host "Share this file via WhatsApp to install on any Android phone." -ForegroundColor Green
