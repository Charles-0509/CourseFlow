param(
  [string]$MavenCmd = "C:\SDK\apache-maven-3.9.15\bin\mvn.cmd",
  [string]$MysqlExe = "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe",
  [string]$DbUser = "codex",
  [string]$DbPassword = "Codex",
  [int]$BackendPort = 8080,
  [int]$FrontendPort = 5173,
  [switch]$SkipDb,
  [switch]$ResetDb
)

$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..")
$Backend = Join-Path $Root "backend"
$Frontend = Join-Path $Root "frontend"
$LogDir = Join-Path $Root "logs"
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null

function Stop-PortProcess([int]$Port) {
  $connections = Get-NetTCPConnection -LocalPort $Port -ErrorAction SilentlyContinue
  $processIds = $connections | Select-Object -ExpandProperty OwningProcess -Unique
  foreach ($processId in $processIds) {
    if ($processId -and $processId -ne $PID) {
      Stop-Process -Id $processId -Force -ErrorAction SilentlyContinue
    }
  }
}

function Test-DatabaseExists {
  if (!(Test-Path $MysqlExe)) {
    throw "mysql.exe not found: $MysqlExe"
  }
  $Sql = 'SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA WHERE SCHEMA_NAME=''course_selection'';'
  $MysqlArgs = @(
    '--default-character-set=utf8mb4',
    '-hlocalhost',
    '-P3306',
    "-u$DbUser",
    "-p$DbPassword",
    '--init-command=SET ROLE ALL',
    '-N',
    '-B',
    '-e',
    $Sql
  )
  $Result = & $MysqlExe @MysqlArgs
  if ($LASTEXITCODE -ne 0) {
    throw 'Failed to check whether database course_selection exists.'
  }
  return ($Result -contains 'course_selection')
}

if ($ResetDb) {
  Write-Host "ResetDb enabled. Reinitializing course_selection ..."
  & (Join-Path $PSScriptRoot "init-db.ps1") -MysqlExe $MysqlExe -User $DbUser -Password $DbPassword
} elseif (!$SkipDb) {
  if (Test-DatabaseExists) {
    Write-Host "Database course_selection already exists. Keeping existing data."
  } else {
    Write-Host "Database course_selection not found. Initializing sample database ..."
    & (Join-Path $PSScriptRoot "init-db.ps1") -MysqlExe $MysqlExe -User $DbUser -Password $DbPassword
  }
} else {
  Write-Host "SkipDb enabled. Database initialization check skipped."
}

if (!(Test-Path $MavenCmd)) {
  throw "找不到 Maven：$MavenCmd"
}

if (!(Test-Path (Join-Path $Frontend "node_modules"))) {
  Write-Host "Installing frontend dependencies ..."
  npm --prefix $Frontend install
}

Stop-PortProcess $BackendPort
Stop-PortProcess $FrontendPort

Write-Host "Building backend jar ..."
& $MavenCmd -f (Join-Path $Backend "pom.xml") -DskipTests package
if ($LASTEXITCODE -ne 0) {
  throw "Backend build failed"
}

$Jar = Get-ChildItem -Path (Join-Path $Backend "target") -Filter "student-course-selection-*.jar" |
  Where-Object { $_.Name -notlike "*.original" } |
  Sort-Object LastWriteTime -Descending |
  Select-Object -First 1
if ($null -eq $Jar) {
  throw "Backend jar not found"
}

$backendArgs = "-NoProfile -ExecutionPolicy Bypass -Command `"`$env:SERVER_PORT='$BackendPort'; `$env:DB_USERNAME='$DbUser'; `$env:DB_PASSWORD='$DbPassword'; java -jar '$($Jar.FullName)' *> '$LogDir\backend.log'`""
$frontendArgs = "-NoProfile -ExecutionPolicy Bypass -Command `"cd '$Frontend'; npm run dev -- --port $FrontendPort *> '$LogDir\frontend.log'`""

Start-Process -WindowStyle Hidden -FilePath "powershell.exe" -ArgumentList $backendArgs
Start-Process -WindowStyle Hidden -FilePath "powershell.exe" -ArgumentList $frontendArgs

Write-Host "Backend:  http://localhost:$BackendPort"
Write-Host "Frontend: http://localhost:$FrontendPort"
Write-Host "Logs:     $LogDir"
Write-Host "Demo accounts: admin/admin123, 202400101001/Sztu@101001, 00001/Sztu@000001"
