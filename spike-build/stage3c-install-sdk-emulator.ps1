# Stage 3c: install Android SDK (doctor --fix) + PICO emulator bundle + AVD.
# Runs detached; progress goes to the console (redirected to stage3c.log by the launcher).
$ErrorActionPreference = 'Continue'
$env:PICO_HOME = 'C:\Users\Administrator\AppData\Local\PICO\sdk'
Write-Host "=== stage3c start $(Get-Date -Format 'HH:mm:ss') ==="
Write-Host "PICO_HOME=$env:PICO_HOME"
Write-Host "--- doctor --fix (installs Android SDK) ---"
pico-cli doctor --fix
Write-Host "DOCTOR_FIX_EXIT: $LASTEXITCODE"
Write-Host "--- emulator install ---"
pico-cli emulator install
Write-Host "EMULATOR_INSTALL_EXIT: $LASTEXITCODE"
Write-Host "--- emulator doctor ---"
pico-cli emulator doctor
Write-Host "EMULATOR_DOCTOR_EXIT: $LASTEXITCODE"
Write-Host "--- create AVD SpaceProgram_Smoke ---"
pico-cli emulator create --name SpaceProgram_Smoke
Write-Host "AVD_CREATE_EXIT: $LASTEXITCODE"
Write-Host "--- emulator list ---"
pico-cli emulator list
Write-Host "=== stage3c done $(Get-Date -Format 'HH:mm:ss') ==="
Write-Host "STAGE3C_DONE"
