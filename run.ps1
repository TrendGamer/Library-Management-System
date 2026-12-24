$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
& (Join-Path $PSScriptRoot 'build.ps1')
& java -jar build/library-management.jar
exit $LASTEXITCODE
