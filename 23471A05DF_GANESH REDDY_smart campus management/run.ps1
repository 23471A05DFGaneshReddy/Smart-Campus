$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (-not (Test-Path "mysql-connector-j-9.7.0.jar")) {
    throw "mysql-connector-j-9.7.0.jar was not found in the project directory."
}

if (-not $env:DB_USER) {
    $env:DB_USER = "root"
}

if (-not $env:DB_PASSWORD) {
    $securePassword = Read-Host "Enter MySQL password for $env:DB_USER" -AsSecureString
    $env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password
}

javac -cp ".;mysql-connector-j-9.7.0.jar" *.java
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

java -cp ".;mysql-connector-j-9.7.0.jar" MainMenu
