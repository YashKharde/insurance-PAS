param([string]$JavaHome)
$ErrorActionPreference = 'Stop'
. "$PSScriptRoot/java.ps1"
$java = Set-ProjectJava -JavaHome $JavaHome
$project = Split-Path $PSScriptRoot -Parent

Push-Location "$project/frontend"
try {
    & npm.cmd ci --no-fund --no-audit
    if ($LASTEXITCODE -ne 0) { throw 'Frontend install failed.' }
    & npm.cmd run build
    if ($LASTEXITCODE -ne 0) { throw 'Angular build failed.' }
} finally {
    Pop-Location
}

Push-Location "$project/backend"
try {
    & .\mvnw.cmd -B -ntp clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Backend checks failed.' }
} finally {
    Pop-Location
}

Write-Host 'Build passed. Run scripts/run.ps1 next.'
