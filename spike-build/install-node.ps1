# Install Node.js LTS (needed for npm -> PICO CLI) on Windows Server 2022.
$ErrorActionPreference = 'Stop'
$index = Invoke-RestMethod -Uri 'https://nodejs.org/dist/index.json'
$lts = ($index | Where-Object { $_.lts } | Select-Object -First 1).version
Write-Host "Latest LTS: $lts"
$url = "https://nodejs.org/dist/$lts/node-$lts-x64.msi"
$msi = "$env:TEMP\node-lts.msi"
Invoke-WebRequest -Uri $url -OutFile $msi
Write-Host "Downloaded $url"
Start-Process msiexec.exe -ArgumentList "/i `"$msi`" /qn /norestart" -Wait
Write-Host "MSI install finished"
& 'C:\Program Files\nodejs\node.exe' --version
& 'C:\Program Files\nodejs\npm.cmd' --version
Write-Host "NODE_INSTALL_OK"
