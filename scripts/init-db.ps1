param(
  [string]$MysqlExe = "C:\Program Files\MySQL\MySQL Server 9.7\bin\mysql.exe",
  [string]$HostName = "localhost",
  [int]$Port = 3306,
  [string]$User = "codex",
  [string]$Password = "Codex",
  [string]$InitCommand = "SET ROLE ALL",
  [switch]$SkipCreateDatabase
)

$ErrorActionPreference = "Stop"
$Root = Resolve-Path (Join-Path $PSScriptRoot "..")
$Schema = Join-Path $Root "database\schema.sql"
$Seed = Join-Path $Root "database\seed.sql"

if (!(Test-Path $MysqlExe)) {
  throw "找不到 mysql.exe：$MysqlExe"
}

Write-Host "Initializing MySQL database on ${HostName}:$Port ..."

function Invoke-MysqlFile([string]$SqlFile) {
  $Command = "`"$MysqlExe`" --default-character-set=utf8mb4 -h$HostName -P$Port -u$User -p$Password --init-command=`"$InitCommand`" < `"$SqlFile`""
  cmd.exe /c $Command
  if ($LASTEXITCODE -ne 0) {
    throw "SQL import failed: $SqlFile"
  }
}

function Invoke-MysqlCommand([string]$Sql) {
  $Command = "`"$MysqlExe`" --default-character-set=utf8mb4 -h$HostName -P$Port -u$User -p$Password --init-command=`"$InitCommand`" -e `"$Sql`""
  cmd.exe /c $Command
  if ($LASTEXITCODE -ne 0) {
    throw "MySQL command failed: $Sql"
  }
}

if (!$SkipCreateDatabase) {
  Invoke-MysqlCommand "CREATE DATABASE IF NOT EXISTS course_selection DEFAULT CHARACTER SET utf8mb4 DEFAULT COLLATE utf8mb4_0900_ai_ci"
}
Invoke-MysqlFile $Schema
Invoke-MysqlFile $Seed
Write-Host "Database course_selection is ready."
