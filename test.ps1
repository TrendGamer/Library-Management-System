$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
& (Join-Path $PSScriptRoot 'build.ps1')
$sources = Get-ChildItem src/test/java -Recurse -Filter *.java | ForEach-Object FullName
& javac -encoding UTF-8 --release 17 -cp build/classes -d build/test-classes $sources
if ($LASTEXITCODE -ne 0) { throw 'Test compilation failed.' }
& java -cp 'build/classes;build/test-classes' library.StoreTest
if ($LASTEXITCODE -ne 0) { throw 'Tests failed.' }
& java '-Djava.awt.headless=true' -cp 'build/classes;build/test-classes' library.ui.FormTest
if ($LASTEXITCODE -ne 0) { throw 'Swing form tests failed.' }
