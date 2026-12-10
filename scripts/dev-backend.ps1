param([string]$JavaHome)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/java.ps1"
$java = Set-ProjectJava -JavaHome $JavaHome
$project = Split-Path $PSScriptRoot -Parent

Push-Location "$project/backend"
try {
    & .\mvnw.cmd -B -ntp spring-boot:run
    if ($LASTEXITCODE -ne 0) { throw 'Spring Boot stopped with an error. See the log above.' }
} finally {
    Pop-Location
}
