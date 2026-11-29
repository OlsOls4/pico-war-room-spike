# Launch the PICO emulator binary DIRECTLY (bypass pico-cli wrapper) with software GPU.
# This avoids the Vulkan crash: -gpu swiftshader_indirect + -no-window (headless).
$ErrorActionPreference = 'Stop'
$env:PICO_HOME = 'C:\Users\Administrator\AppData\Local\PICO\sdk'
$env:ANDROID_AVD_HOME = 'C:\Users\Administrator\.pico\avd'
$env:ANDROID_SDK_HOME = 'C:\Users\Administrator\.pico'
$env:ANDROID_SDK_ROOT = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\system-images'
$env:ANDROID_HOME = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\system-images'
$emu = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\emulator.exe'
$log = 'C:\Users\Administrator\emu-direct.log'
$args = @('-avd','SpaceProgram_Smoke','-no-snapshot','-no-audio','-accel','on','-gpu','swiftshader_indirect','-memory','4096','-verbose')
Write-Host "Launching: $emu $($args -join ' ')"
$p = Start-Process -FilePath $emu -ArgumentList $args -RedirectStandardOutput $log -RedirectStandardError 'C:\Users\Administrator\emu-direct-err.log' -WindowStyle Hidden -PassThru
Write-Host "Started PID: $($p.Id)"
Start-Sleep -Seconds 10
$still = Get-Process -Id $p.Id -ErrorAction SilentlyContinue
if ($still) {
    Write-Host "PROCESS_ALIVE: $($still.ProcessName) PID $($still.Id) CPU $($still.CPU)"
} else {
    Write-Host "PROCESS_GONE (exited within 10s)"
}
Write-Host "--- log tail ---"
Get-Content $log -Tail 15 -ErrorAction SilentlyContinue
Write-Host "LAUNCH_DONE"
