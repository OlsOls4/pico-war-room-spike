# Launch QEMU DIRECTLY, bypassing the emulator.exe wrapper (which runs the
# crashing nativeInfo GPU-detection helper and needs a desktop/Qt window).
# Reuses the exact QEMU command line the wrapper itself built (from its log),
# written to a .bat file so cmd parses the long quoted command line natively.
$ErrorActionPreference = 'Stop'
$log = Get-ChildItem 'C:\Users\Administrator\AppData\Local\Temp\AndroidEmulator\qemu-log\emu-*.log' |
    Sort-Object LastWriteTime -Descending | Select-Object -First 1
Write-Host "Source log: $($log.FullName)"
$line = Get-Content $log.FullName | Where-Object { $_ -match 'Concatenated QEMU options: ' } | Select-Object -First 1
if (-not $line) { throw "No Concatenated QEMU options line found in $($log.FullName)" }
$cmd = $line -replace '^.*Concatenated QEMU options: ', ''
Write-Host "QEMU cmd length: $($cmd.Length) chars"
$bat = 'C:\Users\Administrator\run-qemu-direct.bat'
Set-Content -Path $bat -Value "@echo off`r`n$cmd`r`n" -Encoding Ascii
Write-Host "Wrote $bat"
$p = Start-Process cmd -ArgumentList '/c', $bat -RedirectStandardOutput 'C:\Users\Administrator\qemu-direct.log' -RedirectStandardError 'C:\Users\Administrator\qemu-direct-err.log' -WindowStyle Hidden -PassThru
Write-Host "Started PID: $($p.Id)"
Start-Sleep -Seconds 15
Get-Process qemu-system-x86_64 -ErrorAction SilentlyContinue | Select-Object ProcessName, Id, CPU | Format-Table -AutoSize
Write-Host "QEMU_DIRECT_LAUNCH_DONE"
