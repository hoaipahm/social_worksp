param(
    [string[]]$Tasks = @(':app:assembleDemoSafeDebug', ':app:assembleLiveSafeDebug', ':core:model:test')
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$env:GRADLE_USER_HOME = Join-Path $projectRoot '.tools\gradle-user-home'
$env:ANDROID_USER_HOME = Join-Path $projectRoot '.tools\android-user-home'
Push-Location $projectRoot
try {
    & '.\gradlew.bat' @Tasks --console plain
    if ($LASTEXITCODE -ne 0) { throw "Gradle failed with exit code $LASTEXITCODE." }
}
finally { Pop-Location }
