# Launch emulator (direct binary, swiftshader) detached, then KEEP THIS SESSION
# ALIVE for 5 minutes while it boots (so session teardown cannot kill it),
# then check adb + boot_completed.
$ErrorActionPreference = 'Continue'
$env:PICO_HOME = 'C:\Users\Administrator\AppData\Local\PICO\sdk'
$env:ANDROID_AVD_HOME = 'C:\Users\Administrator\.pico\avd'
$env:ANDROID_SDK_HOME = 'C:\Users\Administrator\.pico'
$env:ANDROID_SDK_ROOT = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\system-images'
$env:ANDROID_HOME = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\system-images'
$emu = 'C:\Users\Administrator\AppData\Local\PICO\sdk\6.2\emulator\emulator.exe'
$args = @('-avd','SpaceProgram_Smoke','-no-snapshot','-no-audio','-accel','on','-gpu','swiftshader_indirect','-memory','4096','-verbose')
$p = Start-Process -FilePath $emu -ArgumentList $args -RedirectStandardOutput 'C:\Users\Administrator\emu-direct.log' -RedirectStandardError 'C:\Users\Administrator\emu-direct-err.log' -WindowStyle Hidden -PassThru
Write-Host "Emulator PID: $($p.Id) launched at $(Get-Date -Format 'HH:mm:ss')"
Write-Host "Waiting 300s for boot (session stays alive)..."
Start-Sleep -Seconds 300
$alive = Get-Process -Id $p.Id -ErrorAction SilentlyContinue
if ($alive) { Write-Host "EMULATOR_ALIVE: PID $($alive.Id) CPU $($alive.CPU)" } else { Write-Host "EMULATOR_GONE" }
$adb = 'C:\Users\Administrator\AppData\Local\Android\Sdk\platform-tools\adb.exe'
& $adb devices
& $adb shell getprop sys.boot_completed 2>&1
Write-Host "LAUNCH_AND_WAIT_DONE"
