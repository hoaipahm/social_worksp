param(
    [Parameter(Mandatory = $true)][string]$Serial,
    [ValidateSet('ColdStart', 'Frames', 'Memory')][string]$Action = 'ColdStart',
    [ValidateSet('app.hopnhat.demo', 'app.hopnhat')][string]$Package = 'app.hopnhat.demo',
    [ValidateRange(1, 10)][int]$Runs = 5
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$adbPath = Join-Path $projectRoot '.tools\android-sdk\platform-tools\adb.exe'
$outputRoot = Join-Path $projectRoot 'docs\evidence\local'
New-Item -ItemType Directory -Force -Path $outputRoot | Out-Null
if (-not (Test-Path -LiteralPath $adbPath)) { throw 'Project-local ADB is not installed.' }
if ($Serial -notmatch '^[A-Za-z0-9._:-]+$') { throw 'Invalid device serial.' }
$deviceState = & $adbPath -s $Serial get-state
if ($LASTEXITCODE -ne 0 -or $deviceState.Trim() -ne 'device') { throw 'The selected device is not authorized.' }

switch ($Action) {
    'ColdStart' {
        $results = for ($index = 0; $index -lt $Runs; $index++) {
            & $adbPath -s $Serial shell am force-stop $Package
            if ($LASTEXITCODE -ne 0) { throw 'Could not stop the selected app.' }
            $result = & $adbPath -s $Serial shell am start -W -n "$Package/app.hopnhat.MainActivity"
            if ($LASTEXITCODE -ne 0 -or ($result -join "`n") -match 'Error:') { throw 'Could not launch the selected app.' }
            $result -join "`n"
            Start-Sleep -Seconds 2
        }
        $results | Set-Content -Encoding UTF8 (Join-Path $outputRoot 'cold-start.txt')
        Write-Output 'Recorded Activity Manager startup times. These do not prove scrolling smoothness.'
    }
    'Frames' {
        & $adbPath -s $Serial shell dumpsys gfxinfo $Package framestats |
            Set-Content -Encoding UTF8 (Join-Path $outputRoot 'frames.txt')
        if ($LASTEXITCODE -ne 0) { throw 'Could not collect app frame statistics.' }
        Write-Output 'Collected frame data for the selected app only. Exercise scrolling before capture.'
    }
    'Memory' {
        & $adbPath -s $Serial shell dumpsys meminfo $Package |
            Set-Content -Encoding UTF8 (Join-Path $outputRoot 'memory.txt')
        if ($LASTEXITCODE -ne 0) { throw 'Could not collect app memory statistics.' }
        Write-Output 'Collected memory data for the selected app only.'
    }
}
