$ErrorActionPreference = 'Stop'

Write-Host 'Galaxy Reward Station - Debug APK build' -ForegroundColor Cyan

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    throw 'JDK 17 が見つかりません。Android Studio の JBR または JDK 17 を設定してください。'
}
if (-not (Get-Command gradle -ErrorAction SilentlyContinue)) {
    throw 'Gradle が見つかりません。Gradle 8.11.1 をインストールし、PATH に追加してください。'
}

$gradleVersion = (gradle --version | Select-String 'Gradle 8\.11\.1')
if (-not $gradleVersion) {
    Write-Warning '推奨Gradleバージョンは8.11.1です。異なるバージョンではビルドに失敗する可能性があります。'
}

gradle --no-daemon assembleDebug
$apk = Join-Path $PSScriptRoot 'app\build\outputs\apk\debug\app-debug.apk'
if (Test-Path $apk) {
    Write-Host "APK generated: $apk" -ForegroundColor Green
} else {
    throw 'ビルドコマンドは終了しましたが、APKが見つかりません。'
}
