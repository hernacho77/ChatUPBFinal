$ErrorActionPreference = "Stop"
$ScriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ScriptDir

Write-Host "=== Generando Iconos de prueba ==="
Add-Type -AssemblyName System.Drawing
$bmp = New-Object System.Drawing.Bitmap(64, 64)
$graphics = [System.Drawing.Graphics]::FromImage($bmp)
$graphics.Clear([System.Drawing.Color]::Teal)
$brush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
$font = New-Object System.Drawing.Font("Arial", 16, [System.Drawing.FontStyle]::Bold)
$graphics.DrawString("UPB", $font, $brush, 8, 20)
$iconStream = New-Object System.IO.FileStream("icon.ico", [System.IO.FileMode]::Create)
$icon = [System.Drawing.Icon]::FromHandle($bmp.GetHicon())
$icon.Save($iconStream)
$iconStream.Close()
$bmp.Save("icon.png", [System.Drawing.Imaging.ImageFormat]::Png)

Write-Host "=== Extrayendo JDK 21 ==="
If (-not (Test-Path "jdk")) {
    Expand-Archive -Path "..\jdk21.zip" -DestinationPath "jdk_extract" -Force
    $subDir = Get-ChildItem "jdk_extract" -Directory | Select-Object -First 1
    Move-Item -Path $subDir.FullName -Destination "jdk" -Force
    Remove-Item "jdk_extract" -Recurse -Force
}

Write-Host "=== Generando JRE compacto ==="
If (-not (Test-Path "jre")) {
    & ".\jdk\bin\jlink.exe" --add-modules java.base,java.sql,java.desktop,java.logging,jdk.unsupported --output "jre" --compress=2 --no-header-files --no-man-pages
}

Write-Host "=== Descargando WiX Toolset ==="
If (-not (Test-Path "wix")) {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Invoke-WebRequest -Uri "https://github.com/wixtoolset/wix3/releases/download/wix3112rtm/wix311-binaries.zip" -OutFile "wix.zip"
    Expand-Archive -Path "wix.zip" -DestinationPath "wix" -Force
}

Write-Host "=== Mapeando archivos del JRE a WiX ==="
& ".\wix\heat.exe" dir "jre" -cg JreComponents -dr INSTALLFOLDER -scom -sreg -srd -var var.JreDir -gg -out jre_components.wxs

Write-Host "=== Compilando Componentes Base (MSI) ==="
& ".\wix\candle.exe" ChatUPB.wxs jre_components.wxs -dJreDir="jre" -arch x64
& ".\wix\light.exe" ChatUPB.wixobj jre_components.wixobj -out ChatUPB.msi -b "jre" -sval

Write-Host "=== Compilando Bootstrapper (EXE) ==="
& ".\wix\candle.exe" Bundle.wxs -ext WixBalExtension
& ".\wix\light.exe" Bundle.wixobj -ext WixBalExtension -out Instalador_ChatUPB.exe -sval

Write-Host "---"
Write-Host "Instalador creado existosamente: Instalador_ChatUPB.exe"
