# Verificador orientado a Windows 10/11. No instala software ni guarda contrasenas.
$root = Split-Path -Parent $PSScriptRoot
$errores = 0
function Resultado([string]$nombre, [bool]$bien, [string]$detalle) {
    if ($bien) { Write-Host "[OK] $nombre - $detalle" -ForegroundColor Green }
    else { Write-Host "[FALTA] $nombre - $detalle" -ForegroundColor Yellow; $script:errores++ }
}
function PuertoActivo([int]$puerto) {
    $cliente = New-Object System.Net.Sockets.TcpClient
    try {
        $ar = $cliente.BeginConnect('127.0.0.1', $puerto, $null, $null)
        if (-not $ar.AsyncWaitHandle.WaitOne(1000)) { return $false }
        $cliente.EndConnect($ar)
        return $true
    } catch { return $false }
    finally { $cliente.Close() }
}
Write-Host "`n=== Biblioteca Escolar: comprobacion inicial ===" -ForegroundColor Cyan
Resultado 'Carpeta backend' (Test-Path (Join-Path $root '01-Backend\mvnw.cmd')) 'Maven Wrapper'
Resultado 'Carpeta Angular' (Test-Path (Join-Path $root '02-Frontend-Angular\package.json')) 'package.json'
Resultado 'Respaldo SQL' (Test-Path (Join-Path $root '03-Base-de-Datos\db_biblioteca_escolar.sql')) 'Archivo de base de datos'
$java = Get-Command java.exe -ErrorAction SilentlyContinue
if ($java) {
    $info = (& java.exe -version 2>&1 | Out-String)
    $coincide = [regex]::Match($info, 'version\s+"(\d+)')
    if (-not $coincide.Success) { $coincide = [regex]::Match($info, 'openjdk\s+(\d+)') }
    $major = if ($coincide.Success) { [int]$coincide.Groups[1].Value } else { 0 }
    Resultado 'Java' ($major -ge 17) "Version detectada: $major (se requiere JDK 17 o superior)"
} else { Resultado 'Java' $false 'Instala JDK 17 o superior (y agrega Java al PATH)' }
$node = Get-Command node.exe -ErrorAction SilentlyContinue
if ($node) {
    $version = (& node.exe --version).Trim()
    $v = [version]($version.TrimStart('v'))
    $compatible = ($v.Major -eq 20 -and $v -ge [version]'20.19.0') -or ($v.Major -eq 22 -and $v -ge [version]'22.12.0') -or ($v.Major -eq 24 -and $v -ge [version]'24.0.0')
    Resultado 'Node.js' $compatible "Detectado $version (recomendado 22.12+ o 24.x para Angular 21)"
} else { Resultado 'Node.js' $false 'Instala Node.js compatible con Angular 21' }
Resultado 'npm' ([bool](Get-Command npm.cmd -ErrorAction SilentlyContinue)) 'Se utiliza para instalar Angular'
Resultado 'MySQL Server' (PuertoActivo 3306) 'Debe estar iniciado y escuchar en el puerto 3306'
Write-Host "`n=== Estado de los puertos web ===" -ForegroundColor Cyan
if (PuertoActivo 8081) { Write-Host '[INFO] Puerto 8081 ocupado. Puede estar ejecutandose el backend.' }
else { Write-Host '[INFO] Puerto 8081 libre para Spring Boot.' }
if (PuertoActivo 4200) { Write-Host '[INFO] Puerto 4200 ocupado. Puede estar ejecutandose Angular.' }
else { Write-Host '[INFO] Puerto 4200 libre para Angular.' }
Write-Host "`n=== Resultado ===" -ForegroundColor Cyan
if ($errores -eq 0) { Write-Host 'Requisitos basicos presentes. Aun debes importar MySQL y crear biblioteca_app una vez.' -ForegroundColor Green }
else { Write-Host "$errores requisito(s) ausente(s). Revisa README.md." -ForegroundColor Yellow }
Write-Host 'Instaladores oficiales: https://adoptium.net/  https://nodejs.org/  https://dev.mysql.com/downloads/mysql/'
