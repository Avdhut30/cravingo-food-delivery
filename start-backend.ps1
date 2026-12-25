param([switch]$TestOnly)
$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not $env:JAVA_HOME) {
    $bundledJava = 'C:\Program Files\Android\Android Studio\jbr'
    if (Test-Path -LiteralPath "$bundledJava\bin\java.exe") { $env:JAVA_HOME = $bundledJava }
}
if (-not $env:JAVA_HOME -or -not (Test-Path -LiteralPath "$env:JAVA_HOME\bin\java.exe")) { throw 'Set JAVA_HOME to JDK 17 or later.' }
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
$cachedMaven = Get-ChildItem -LiteralPath "$env:USERPROFILE\.m2\wrapper\dists" -Filter mvn.cmd -Recurse -ErrorAction SilentlyContinue | Sort-Object FullName -Descending | Select-Object -First 1
$mavenCommand = if ($cachedMaven) { $cachedMaven.FullName } else { Join-Path $PSScriptRoot 'food-delivery-backend\mvnw.cmd' }
if ($TestOnly) {
    & $mavenCommand -o -f food-delivery-backend/pom.xml test
    exit $LASTEXITCODE
}
$existingBackend = Get-NetTCPConnection -LocalPort 8082 -State Listen -ErrorAction SilentlyContinue
if ($existingBackend) { throw "Port 8082 is already in use (PID $($existingBackend[0].OwningProcess)). Stop the previous backend in its terminal with Ctrl+C, then rerun this script." }
docker compose up -d --wait postgres-db
if ($LASTEXITCODE -ne 0) { throw 'PostgreSQL could not start. Check Docker Desktop is running and accessible to your Windows account.' }
& $mavenCommand -f food-delivery-backend/pom.xml spring-boot:run '-Dspring-boot.run.profiles=local'
exit $LASTEXITCODE
