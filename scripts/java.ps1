function Set-ProjectJava {
    param([string]$JavaHome)

    $candidates = @($JavaHome, $env:JAVA_HOME)
    $jdkFolder = Join-Path $env:USERPROFILE '.jdks'
    if (Test-Path -LiteralPath $jdkFolder) {
        $candidates += Get-ChildItem -LiteralPath $jdkFolder -Directory |
            Where-Object { $_.Name -match '21' } |
            Select-Object -ExpandProperty FullName
    }

    foreach ($candidate in $candidates) {
        if (-not $candidate) { continue }
        $java = Join-Path $candidate 'bin/java.exe'
        if (-not (Test-Path -LiteralPath $java)) { continue }
        $version = & $java -version 2>&1 | Out-String
        if ($version -match 'version "21[\."]') {
            $env:JAVA_HOME = $candidate
            return $java
        }
    }

    throw 'Java 21 is required. Set JAVA_HOME or pass -JavaHome with your JDK 21 folder.'
}
