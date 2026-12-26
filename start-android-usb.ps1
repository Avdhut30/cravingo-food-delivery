param([switch]$CheckOnly)
$ErrorActionPreference='Stop'
$adbPath=Join-Path $env:LOCALAPPDATA 'Android\Sdk\platform-tools\adb.exe'
if(-not (Test-Path -LiteralPath $adbPath)) {
    $adbCommand=Get-Command adb -ErrorAction SilentlyContinue
    if(-not $adbCommand) { throw 'Install Android SDK Platform Tools, or add adb to PATH.' }
    $adbPath=$adbCommand.Source
}
$previousAdbErrorPreference=$ErrorActionPreference
$ErrorActionPreference='Continue'
$devicesOutput=& $adbPath devices 2>$null
$adbExit=$LASTEXITCODE
$ErrorActionPreference=$previousAdbErrorPreference
if($adbExit -ne 0) { throw 'adb could not list devices. Check Android SDK Platform Tools and reconnect the phone.' }
$authorized=@($devicesOutput | Where-Object { $_ -match '^\S+\s+device$' })
if($authorized.Count -eq 0) { throw 'Connect Android by USB, enable USB debugging in Developer options, unlock the phone and approve this PC, then retry.' }
if($authorized.Count -gt 1) { throw 'Connect only the Android phone you want to use, then retry.' }
if($CheckOnly) { Write-Host 'One authorized Android device is available.';return }
$serial=($authorized[0] -split '\s+')[0]
try {
    $health=Invoke-RestMethod -Uri 'http://127.0.0.1:4002/backend/actuator/health' -TimeoutSec 5
    if($health.status -ne 'UP') { throw 'Backend not ready' }
} catch { throw 'Start the backend and run start-mobile.ps1 first.' }
& $adbPath -s $serial reverse tcp:4002 tcp:4002
if($LASTEXITCODE -ne 0) { throw 'USB forwarding failed. Reconnect your phone and retry.' }
Write-Host 'Open http://localhost:4002 in Chrome ON YOUR PHONE.' -ForegroundColor Green
Write-Host 'Allow location when asked. Keep USB connected while testing GPS.'
Write-Host 'To remove forwarding later: adb reverse --remove tcp:4002'
