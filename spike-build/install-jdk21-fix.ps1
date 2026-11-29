# Install Temurin JDK 21 via the Adoptium INSTALLER endpoint (returns a real .msi).
# (The earlier attempt used the binary endpoint, which returns a .zip, not an .msi.)
$ErrorActionPreference = 'Stop'
Write-Host "Downloading Temurin JDK 21 installer (.msi)..."
Invoke-WebRequest -Uri 'https://api.adoptium.net/v3/installer/latest/21/ga/windows/x64/jdk/hotspot/normal/eclipse' -OutFile "$env:TEMP\temurin21-installer.msi"
$f = Get-Item "$env:TEMP\temurin21-installer.msi"
Write-Host "Downloaded: $($f.Length) bytes"
# Sanity: a real MSI starts with the OLE compound magic D0 CF 11 E0; a zip starts with PK.
$head = [System.IO.File]::ReadAllBytes($f.FullName)[0..3]
Write-Host ("First bytes: " + (($head | ForEach-Object { $_.ToString('X2') }) -join ' '))
$p = Start-Process msiexec.exe -ArgumentList "/i `"$env:TEMP\temurin21-installer.msi`" /qn /norestart" -Wait -PassThru
Write-Host "msiexec exit code: $($p.ExitCode)"
if ($p.ExitCode -ne 0) { throw "msiexec failed with exit code $($p.ExitCode)" }
$javaExe = Get-ChildItem 'C:\Program Files\Eclipse Adoptium' -Recurse -Filter 'java.exe' -ErrorAction SilentlyContinue | Select-Object -First 1
if (-not $javaExe) { throw "java.exe still not found under Eclipse Adoptium" }
Write-Host "java at: $($javaExe.FullName)"
& $javaExe.FullName -version
Write-Host "JDK21_INSTALL_OK"
