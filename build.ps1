$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force build/classes, build/test-classes | Out-Null
$sources = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
& javac -encoding UTF-8 --release 17 -d build/classes $sources
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed.' }
& jar --create --file build/library-management.jar --main-class library.Main -C build/classes .
if ($LASTEXITCODE -ne 0) { throw 'JAR creation failed.' }
Write-Output 'Built build/library-management.jar'
