# Install Git for Windows + Temurin JDK 21 (both required by the PICO toolchain).
$ErrorActionPreference = 'Stop'

# --- Git ---
Write-Host "Fetching latest Git for Windows release..."
$rel = Invoke-RestMethod -Uri 'https://api.github.com/repos/git-for-windows/git/releases/latest' -Headers @{ 'User-Agent' = 'pico-setup' }
$asset = $rel.assets | Where-Object { $_.name -match '^Git-.*-64-bit\.exe$' } | Select-Object -First 1
Write-Host "Git asset: $($asset.name)"
Invoke-WebRequest -Uri $asset.browser_download_url -OutFile "$env:TEMP\git-installer.exe"
Start-Process "$env:TEMP\git-installer.exe" -ArgumentList '/VERYSILENT','/NORESTART' -Wait
Write-Host "Git installed"
& 'C:\Program Files\Git\bin\git.exe' --version

# --- Temurin JDK 21 ---
Write-Host "Downloading Temurin JDK 21..."
Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/binary/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile "$env:TEMP\temurin21.msi"
Start-Process msiexec.exe -ArgumentList "/i `"$env:TEMP\temurin21.msi`" /qn /norestart" -Wait
Write-Host "JDK MSI installed"
$javaExe = Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Recurse -Filter 'java.exe' -ErrorAction SilentlyContinue | Select-Object -First 1
if ($javaExe) { & $javaExe.FullName -version } else { Write-Host "java.exe not found under Eclipse Adoptium" }
Write-Host "GIT_JDK_INSTALL_OK"
