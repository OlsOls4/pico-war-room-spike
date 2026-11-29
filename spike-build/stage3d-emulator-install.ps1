# Stage 3d: install PICO emulator bundle + create AVD SpaceProgram_Smoke + doctor.
# Runs detached; output goes to stage3d.log via the launcher.
$ErrorActionPreference = 'Continue'
$env:PICO_HOME = 'C:\Users\Administrator\AppData\Local\PICO\sdk'
Write-Host "=== stage3d start $(Get-Date -Format 'HH:mm:ss') ==="
Write-Host "--- emulator install --yes ---"
pico-cli emulator install --yes
Write-Host "EMULATOR_INSTALL_EXIT: $LASTEXITCODE"
Write-Host "--- emulator create --avd SpaceProgram_Smoke --yes ---"
pico-cli emulator create --avd SpaceProgram_Smoke --yes
Write-Host "AVD_CREATE_EXIT: $LASTEXITCODE"
Write-Host "--- emulator doctor ---"
pico-cli emulator doctor
Write-Host "EMULATOR_DOCTOR_EXIT: $LASTEXITCODE"
Write-Host "--- emulator list ---"
pico-cli emulator list
Write-Host "=== stage3d done $(Get-Date -Format 'HH:mm:ss') ==="
Write-Host "STAGE3D_DONE"
