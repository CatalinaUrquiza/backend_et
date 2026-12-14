$ErrorActionPreference = 'Stop'

$backend = $PSScriptRoot
$workspaceRoot = Split-Path -Parent $backend
$frontend = Join-Path $workspaceRoot 'frontend_et'
$mavenWrapper = Join-Path $backend 'mvnw.cmd'

foreach ($requiredPath in @($mavenWrapper, (Join-Path $frontend 'package.json'))) {
    if (-not (Test-Path -LiteralPath $requiredPath)) {
        throw "No se encontró '$requiredPath'. Ubica las carpetas backend_et y frontend_et dentro de una misma carpeta."
    }
}

foreach ($commandName in @('java', 'npm')) {
    if (-not (Get-Command $commandName -ErrorAction SilentlyContinue)) {
        throw "No se encontró '$commandName' en PATH. Instálalo o configura PATH y vuelve a ejecutar iniciar."
    }
}

$javaVersionOutput = (& $env:ComSpec /d /c 'java -version 2>&1') -join [Environment]::NewLine
if ($LASTEXITCODE -ne 0 -or $javaVersionOutput -notmatch 'version "(?:1\.)?(\d+)') {
    throw 'No se pudo determinar la versión de Java instalada.'
}
if ([int]$Matches[1] -lt 21) {
    throw "Se requiere Java 21 o superior. Versión detectada: $($Matches[1])."
}

function Test-PortOpen {
    param([int]$Port)

    return [bool](Test-NetConnection -ComputerName '127.0.0.1' -Port $Port -InformationLevel Quiet -WarningAction SilentlyContinue)
}

function Wait-ForPort {
    param(
        [string]$ServiceName,
        [int]$Port,
        [int]$TimeoutSeconds = 180
    )

    $deadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)
    while ([DateTime]::UtcNow -lt $deadline) {
        if (Test-PortOpen -Port $Port) {
            Write-Host "$ServiceName está disponible en el puerto $Port."
            return
        }

        Start-Sleep -Seconds 2
    }

    throw "No se detectó $ServiceName en el puerto $Port después de $TimeoutSeconds segundos. Revisa la ventana del servicio."
}

function Start-BackendService {
    param(
        [string]$Module,
        [int]$Port
    )

    if (Test-PortOpen -Port $Port) {
        Write-Host "$Module ya parece estar iniciado (puerto $Port); no abriré una instancia duplicada."
        return
    }

    $command = "title $Module && cd /d `"$backend`" && mvnw.cmd -pl $Module spring-boot:run"
    Start-Process -FilePath $env:ComSpec -ArgumentList @('/k', $command) -WorkingDirectory $backend | Out-Null
}

if (-not (Test-PortOpen -Port 3306)) {
    throw 'MySQL no está disponible en localhost:3306. Inícialo desde Laragon y vuelve a ejecutar iniciar. La base ferreteria_maestros debe existir.'
}

if (-not (Test-Path -LiteralPath (Join-Path $frontend 'node_modules'))) {
    throw "No se encontraron las dependencias del frontend. Ejecuta 'npm install' dentro de '$frontend' y vuelve a iniciar."
}

Write-Host 'Instalando los módulos Maven requeridos...'
Push-Location $backend
try {
    & $mavenWrapper '-DskipTests' 'install'
    if ($LASTEXITCODE -ne 0) {
        throw "La instalación Maven terminó con código $LASTEXITCODE."
    }
}
finally {
    Pop-Location
}

Start-BackendService -Module 'auth-service' -Port 8081
Start-BackendService -Module 'catalog-service' -Port 8082
Wait-ForPort -ServiceName 'auth-service' -Port 8081
Wait-ForPort -ServiceName 'catalog-service' -Port 8082

Start-BackendService -Module 'order-service' -Port 8083
Start-BackendService -Module 'contact-service' -Port 8084
Wait-ForPort -ServiceName 'order-service' -Port 8083
Wait-ForPort -ServiceName 'contact-service' -Port 8084

if (Test-PortOpen -Port 5173) {
    Write-Host 'El frontend ya parece estar iniciado (puerto 5173); no abriré otra instancia.'
}
else {
    $frontendCommand = "title frontend_et && cd /d `"$frontend`" && npm.cmd run dev -- --host 127.0.0.1"
    Start-Process -FilePath $env:ComSpec -ArgumentList @('/k', $frontendCommand) -WorkingDirectory $frontend | Out-Null
}

Wait-ForPort -ServiceName 'frontend_et' -Port 5173
Write-Host ''
Write-Host 'Proyecto iniciado:'
Write-Host '  Frontend:        http://localhost:5173'
Write-Host '  Auth service:    http://localhost:8081'
Write-Host '  Catalog service: http://localhost:8082'
Write-Host '  Order service:   http://localhost:8083'
Write-Host '  Contact service: http://localhost:8084'
Start-Process 'http://localhost:5173/login'
