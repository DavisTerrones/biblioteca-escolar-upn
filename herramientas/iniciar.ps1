# Inicia el sistema local. Las contrasenas se solicitan y solo pasan a los procesos hijos mediante variables de entorno.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $root '01-Backend'
$frontend = Join-Path $root '02-Frontend-Angular'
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
function TextoSeguro([string]$mensaje) {
    $seguro = Read-Host $mensaje -AsSecureString
    $puntero = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($seguro)
    try { return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($puntero) }
    finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($puntero) }
}
Write-Host '=== INICIO DE BIBLIOTECA ESCOLAR ===' -ForegroundColor Cyan
if (-not (Test-Path (Join-Path $backend 'mvnw.cmd'))) { throw 'No se encontro 01-Backend\mvnw.cmd.' }
if (-not (Test-Path (Join-Path $frontend 'package.json'))) { throw 'No se encontro 02-Frontend-Angular\package.json.' }
if (-not (Get-Command java.exe -ErrorAction SilentlyContinue)) { throw 'Falta Java. Ejecuta 01_COMPROBAR_EQUIPO.cmd.' }
if (-not (Get-Command node.exe -ErrorAction SilentlyContinue)) { throw 'Falta Node.js. Ejecuta 01_COMPROBAR_EQUIPO.cmd.' }
if (-not (Get-Command npm.cmd -ErrorAction SilentlyContinue)) { throw 'Falta npm. Ejecuta 01_COMPROBAR_EQUIPO.cmd.' }
if (-not (PuertoActivo 3306)) { throw 'MySQL no esta iniciado en el puerto 3306. Consulta README.md.' }
if (PuertoActivo 8081) { throw 'El puerto 8081 ya esta ocupado. Cierra el backend anterior para evitar duplicados.' }
if (PuertoActivo 4200) { throw 'El puerto 4200 ya esta ocupado. Cierra Angular anterior para evitar duplicados.' }
$proxyPath = Join-Path $frontend 'proxy.conf.json'
if ((Test-Path $proxyPath) -and -not ((Get-Content $proxyPath -Raw) -match ':8081')) {
    throw 'El proxy de Angular no apunta a 8081. Revisa 02-Frontend-Angular\proxy.conf.json.'
}
$props = Join-Path $backend 'src\main\resources\application.properties'
if ((Test-Path $props) -and -not ((Get-Content $props -Raw) -match '(?m)^server\.port=8081\s*$')) {
    throw 'El puerto del backend no es 8081. Revisa application.properties.'
}
if (-not (Test-Path (Join-Path $frontend 'node_modules'))) {
    Write-Host "`nInstalando dependencias Angular por primera vez (requiere Internet)..." -ForegroundColor Cyan
    Push-Location $frontend
    try {
        if (Test-Path 'package-lock.json') { & npm.cmd ci --no-audit --no-fund }
        else { & npm.cmd install --no-audit --no-fund }
        if ($LASTEXITCODE -ne 0) { throw 'No se pudieron instalar las dependencias de Angular.' }
    } finally { Pop-Location }
}
Write-Host "`nEstas son contrasenas LOCALES; no se guardan en archivos del proyecto." -ForegroundColor DarkCyan
$env:DB_PASSWORD = TextoSeguro 'Contrasena del usuario MySQL biblioteca_app'
if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) { throw 'La contrasena de MySQL no puede estar vacia.' }
$env:BIBLIOTECA_TEST_PASSWORD = TextoSeguro 'Elige una contrasena temporal para bibliotecario'
if ([string]::IsNullOrWhiteSpace($env:BIBLIOTECA_TEST_PASSWORD)) { throw 'La contrasena del bibliotecario no puede estar vacia.' }
Write-Host "`nAbriendo ventanas de Spring Boot y Angular..." -ForegroundColor Cyan
try {
    Start-Process -FilePath $env:ComSpec -ArgumentList @('/k','call mvnw.cmd spring-boot:run') -WorkingDirectory $backend
    Start-Sleep -Seconds 2
    Start-Process -FilePath $env:ComSpec -ArgumentList @('/k','call npm.cmd start') -WorkingDirectory $frontend
} finally {
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:BIBLIOTECA_TEST_PASSWORD -ErrorAction SilentlyContinue
}
Write-Host 'El sistema abre dos ventanas: backend y frontend. Mantenlas abiertas.'
Write-Host 'Buscando el sitio en http://127.0.0.1:4200 ...'
$abierto = $false
for ($i=0; $i -lt 90; $i++) {
    Start-Sleep -Seconds 2
    if ((PuertoActivo 4200) -and (PuertoActivo 8081)) {
        try {
            $pagina = Invoke-WebRequest -Uri 'http://127.0.0.1:4200/' -UseBasicParsing -TimeoutSec 3
            $catalogo = Invoke-WebRequest -Uri 'http://127.0.0.1:8081/api/v1/libros' -UseBasicParsing -TimeoutSec 3
            if (($pagina.StatusCode -eq 200) -and ($catalogo.StatusCode -eq 200)) {
                Start-Process 'http://127.0.0.1:4200/'
                $abierto = $true
                break
            }
        } catch { }
    }
}
if ($abierto) {
    Write-Host 'Navegador abierto. En Angular usa bibliotecario y la contrasena temporal que elegiste.' -ForegroundColor Green
} else {
    Write-Host 'No se confirmo el inicio del frontend. Revisa los mensajes en las dos ventanas.' -ForegroundColor Yellow
    Write-Host 'Si las ventanas indican que todo inicio, abre manualmente http://127.0.0.1:4200/'
}
