# Launcher: start stage3d detached; progress lands in stage3d.log.
$ErrorActionPreference = 'Stop'
Start-Process powershell -ArgumentList '-NoProfile','-ExecutionPolicy','Bypass','-File','C:\Users\Administrator\stage3d-emulator-install.ps1' -RedirectStandardOutput 'C:\Users\Administrator\stage3d.log' -RedirectStandardError 'C:\Users\Administrator\stage3d-err.log' -WindowStyle Hidden
Write-Host "stage3d launched detached; log: C:\Users\Administrator\stage3d.log"
Write-Host "LAUNCHED"
