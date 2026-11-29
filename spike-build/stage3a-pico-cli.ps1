# Stage 3a: install PICO CLI, run Cursor-only setup, doctor.
$ErrorActionPreference = 'Stop'
Write-Host "node: $(node --version)  npm: $(npm --version)"
npm install -g @picoxr/pico-cli
Write-Host "pico-cli: $(pico-cli --version)"
pico-cli setup --region row --yes --agent-tool cursor
Write-Host "SETUP_DONE"
pico-cli doctor
Write-Host "DOCTOR_DONE"
