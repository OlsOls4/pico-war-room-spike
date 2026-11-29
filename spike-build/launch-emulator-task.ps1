# Run the PICO emulator as a Scheduled Task in the interactive (desktop) session.
# A GUI app launched from SSH has no desktop; a scheduled task with /IT runs it
# in the logged-on Administrator's desktop session, where Qt/GPU init can proceed.
$ErrorActionPreference = 'Stop'
# Machine-level env so the task's process inherits them.
[Environment]::SetEnvironmentVariable('ANDROID_AVD_HOME', 'C:\Users\Administrator\.pico\avd', 'Machine')
[Environment]::SetEnvironmentVariable('ANDROID_SDK_HOME', 'C:\Users\Administrator\.pico', 'Machine')
[Environment]::SetEnvironmentVariable('ANDROID_SDK_ROOT', 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\system-images', 'Machine')
[Environment]::SetEnvironmentVariable('ANDROID_HOME', 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\system-images', 'Machine')
Write-Host "env vars set (Machine)"
$emu = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\emulator.exe'
$emuArgs = '-avd SpaceProgram_Smoke -no-snapshot -no-audio -accel on -gpu swiftshader_indirect -memory 4096'
# Create the task (interactive, run as Administrator, run on demand). /f overwrites if present.
schtasks /create /tn PicoEmu /tr "`"$emu`" $emuArgs" /sc once /st 00:00 /ru Administrator /it /f | Out-Null
Write-Host "task PicoEmu created"
schtasks /run /tn PicoEmu | Out-Null
Write-Host "task PicoEmu started"
Start-Sleep -Seconds 15
Get-Process emulator, qemu-system-x86_64 -ErrorAction SilentlyContinue | Select-Object ProcessName, Id, CPU | Format-Table -AutoSize
Write-Host "TASK_LAUNCH_DONE"
