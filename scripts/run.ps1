param([string]$JavaHome)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/java.ps1"
$java = Set-ProjectJava -JavaHome $JavaHome
$project = Split-Path $PSScriptRoot -Parent
$jar = "$project/backend/target/policy-lab-2.0.0.jar"

if (-not (Test-Path -LiteralPath $jar)) {
    throw 'Build first: ./scripts/build.ps1'
}

Write-Host 'Open http://127.0.0.1:8080 after Spring Boot starts. Press Ctrl+C to stop.'
Push-Location "$project/backend"
try {
    & $java -jar $jar
    if ($LASTEXITCODE -ne 0) { throw 'Spring Boot stopped with an error. See the log above.' }
} finally {
    Pop-Location
}
