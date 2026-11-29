# Stage 3b: re-run PICO setup (Git + Java now present), then doctor.
$ErrorActionPreference = 'Continue'
Write-Host "node: $(node --version)  npm: $(npm --version)"
Write-Host "git: $(git --version)"
Write-Host "java: $(java -version 2>&1 | Select-Object -First 1)"
pico-cli setup --region row --yes --agent-tool cursor
Write-Host "SETUP_EXIT: $LASTEXITCODE"
pico-cli doctor
Write-Host "DOCTOR_DONE"
