param(
    [switch]$Test
)

$ErrorActionPreference = "Stop"
$projectRoot = $PSScriptRoot
$outputDirectory = Join-Path $projectRoot "build\classes"
$driver = Join-Path $projectRoot "lib\mysql-connector-j-26.10.0.jar"

if (-not (Test-Path $driver)) {
    throw "Driver MySQL non trovato: $driver"
}

$javac = Get-Command javac -ErrorAction SilentlyContinue
if ($null -eq $javac) {
    throw "JDK non trovato nel PATH. Installa/configura JDK 17 e riapri il terminale."
}

$previousErrorActionPreference = $ErrorActionPreference
$ErrorActionPreference = "Continue"
$javaVersion = & java -version 2>&1 | Out-String
$ErrorActionPreference = $previousErrorActionPreference
if ($LASTEXITCODE -ne 0 -or $javaVersion -notmatch 'version "17\.') {
    throw "Java 17 is required. Detected version: $javaVersion"
}

New-Item -ItemType Directory -Force $outputDirectory | Out-Null
$sourceFiles = Get-ChildItem (Join-Path $projectRoot "src") -Recurse -Filter "*.java" |
    ForEach-Object { $_.FullName }

& $javac.Source -Xlint:all -Werror -encoding UTF-8 `
    -cp $driver -d $outputDirectory $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "Compilazione fallita. Controlla il primo messaggio di errore javac sopra."
}

Write-Host "Compilazione completata: $outputDirectory"

if ($Test) {
    $classPath = "$outputDirectory;$driver"
    & java -cp $classPath test.BackendSelfTest
    if ($LASTEXITCODE -ne 0) {
        throw "Test falliti."
    }
}
