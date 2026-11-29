# Launcher: persist PICO_HOME for future sessions, then start stage3c detached
# so the SSH session returns immediately; progress lands in stage3c.log.
$ErrorActionPreference = 'Stop'
# Persist PICO_HOME at machine level so every future session (SSH, new shells) has it.
[Environment]::SetEnvironmentVariable('PICO_HOME', 'C:\Users\Administrator\AppData\Local\PICO\sdk', 'Machine')
Write-Host "PICO_HOME persisted (Machine)"
Start-Process powershell -ArgumentList '-NoProfile','-ExecutionPolicy','Bypass','-File','C:\Users\Administrator\stage3c-install-sdk-emulator.ps1' -RedirectStandardOutput 'C:\Users\Administrator\stage3c.log' -RedirectStandardError 'C:\Users\Administrator\stage3c-err.log' -WindowStyle Hidden
Write-Host "stage3c launched detached; log: C:\Users\Administrator\stage3c.log"
Get-Content 'C:\Users\Administrator\stage3c.log' -ErrorAction SilentlyContinue | Select-Object -Last 5
Write-Host "LAUNCHED"
